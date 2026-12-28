package in.whiterobe.meditation;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class OshoWorldDiscourse {
    static final String ATTRIBUTION = "Downloaded from OshoWorld.com";
    static final String ORIGIN = "https://oshoworld.com";
    private static final String AUDIO_PREFIX = "/wp-content/uploads/newAudios/";
    private static final int PAGE_SIZE = 10;
    private static final int MAX_METADATA_BYTES = 4 * 1024 * 1024;
    private static final long MAX_AUDIO_BYTES = 512L * 1024 * 1024;
    private static final Pattern PAGE_DATA = Pattern.compile(
            "<script\\b[^>]*\\bid=[\"']__NEXT_DATA__[\"'][^>]*>(.*?)</script>",
            Pattern.DOTALL);

    interface Metadata {
        String read(String path, JSONObject body) throws Exception;
    }

    static final class Series {
        final String slug, title, language;
        final boolean container;

        Series(String slug, String title, String language, boolean container) {
            this.slug = slug;
            this.title = title;
            this.language = language;
            this.container = container;
        }
    }

    static final class Episode {
        final String path, title, duration;

        private Episode(String path, String title, String duration) {
            this.path = path;
            this.title = title;
            this.duration = duration;
        }
    }

    static final class Page<T> {
        final List<T> items;
        final int total;

        Page(List<T> items, int total) {
            this.items = items;
            this.total = total;
        }

        boolean hasMore(int viewedCount) {
            return !items.isEmpty() && viewedCount < total;
        }
    }

    static final class Detail {
        final String id;
        final Page<Episode> first;
        final boolean container;

        Detail(String id, Page<Episode> first, boolean container) {
            this.id = id;
            this.first = first;
            this.container = container;
        }
    }

    private final Metadata metadata;

    OshoWorldDiscourse() {
        this(OshoWorldDiscourse::readMetadata);
    }

    OshoWorldDiscourse(Metadata metadata) {
        this.metadata = metadata;
    }

    Page<Series> series(String language, int page) throws Exception {
        if (!"english".equals(language) && !"hindi".equals(language)) throw new IOException("Unsupported language");
        JSONObject request = new JSONObject().put("page", page).put("sortBy", "name").put("language", language);
        JSONObject result = api("search-series-home", request);
        return seriesPage(result, "items", language);
    }

    Detail detail(Series series) throws Exception {
        Matcher match = PAGE_DATA.matcher(metadata.read("/" + series.slug, null));
        if (!match.find()) throw new IOException("Discourse page metadata missing");
        JSONObject page = new JSONObject(match.group(1)).getJSONObject("props").getJSONObject("pageProps")
                .getJSONObject("data").getJSONObject("pageData");
        JSONObject category = page.getJSONObject("categoryData");
        if (!series.slug.equals(category.optString("slug")) || !series.language.equals(category.optString("language"))) {
            throw new IOException("Unexpected discourse source");
        }
        String id = category.getString("_id");
        if (id.isEmpty() || id.length() > 100) throw new IOException("Invalid discourse series ID");
        if (series.container) return new Detail(id, null, true);
        if (!"series".equals(category.optString("category_type")) || !"audio".equals(page.optString("pageType"))) {
            throw new IOException("Expected a spoken discourse series");
        }
        return new Detail(id, episodePage(page), false);
    }

    Page<Series> subseries(Series parent, Detail detail, int page) throws Exception {
        JSONObject result = api("subseries-filter", detailRequest(detail.id, page).put("sortBy", "index-dsc"));
        return seriesPage(result, "listData", parent.language);
    }

    Page<Episode> episodes(Detail detail, int page) throws Exception {
        if (detail.container) throw new IOException("Select a discourse subseries");
        if (page == 1) return detail.first;
        return episodePage(api("series-filter", detailRequest(detail.id, page).put("search", "")));
    }

    private static JSONObject detailRequest(String id, int page) throws Exception {
        return new JSONObject().put("currentId", id).put("page", page).put("perPage", PAGE_SIZE);
    }

    private JSONObject api(String name, JSONObject request) throws Exception {
        return new JSONObject(metadata.read("/api/server/audio/" + name, request));
    }

    private static Page<Series> seriesPage(JSONObject result, String key, String language) throws Exception {
        JSONArray rows = result.getJSONArray(key);
        List<Series> series = new ArrayList<>();
        for (int i = 0; i < rows.length(); i++) {
            JSONObject item = rows.getJSONObject(i);
            String slug = item.getString("slug");
            if (!slug.matches("[a-zA-Z0-9][a-zA-Z0-9_-]{0,239}")) {
                throw new IOException("Unexpected discourse series link");
            }
            series.add(new Series(slug, item.getString("title"), language, item.has("countSeries")));
        }
        return new Page<>(series, total(result, rows.length()));
    }

    private static Page<Episode> episodePage(JSONObject result) throws Exception {
        JSONArray rows = result.getJSONArray("listData");
        List<Episode> episodes = new ArrayList<>();
        for (int i = 0; i < rows.length(); i++) {
            JSONObject item = rows.getJSONObject(i);
            String path = item.getString("file");
            mediaUri(path);
            episodes.add(new Episode(path, item.getString("title"), item.optString("duration")));
        }
        return new Page<>(episodes, total(result, rows.length()));
    }

    private static int total(JSONObject page, int itemCount) throws Exception {
        Object raw = page.get("total");
        if (raw instanceof Number) return Math.max(itemCount, ((Number) raw).intValue());
        if (raw instanceof JSONArray) {
            JSONArray list = (JSONArray) raw;
            if (list.length() > 0) return Math.max(itemCount, list.getJSONObject(0).getInt("total"));
            if (itemCount == 0) return 0;
        }
        throw new IOException("Unexpected discourse pagination");
    }

    static URI mediaUri(String path) throws IOException {
        try {
            if (!path.startsWith(AUDIO_PREFIX) || path.length() > 1500
                    || path.toLowerCase(Locale.ROOT).matches(".*%(2f|5c|25|00).*")) {
                throw new IOException("Unexpected discourse file path");
            }
            URI uri = URI.create(ORIGIN + path);
            String decoded = uri.getPath();
            if (!"https".equals(uri.getScheme()) || !"oshoworld.com".equals(uri.getHost())
                    || uri.getPort() != -1 || uri.getRawUserInfo() != null
                    || uri.getRawQuery() != null || uri.getRawFragment() != null
                    || decoded.indexOf('\\') >= 0 || !decoded.toLowerCase(Locale.ROOT).endsWith(".mp3")) {
                throw new IOException("Unexpected discourse file URL");
            }
            String[] segments = decoded.substring(AUDIO_PREFIX.length()).split("/", -1);
            if (segments.length < 2) throw new IOException("Missing discourse folder");
            for (String segment : segments) {
                if (segment.isEmpty() || ".".equals(segment) || "..".equals(segment)
                        || segment.codePoints().anyMatch(Character::isISOControl)) {
                    throw new IOException("Unexpected discourse file path");
                }
            }
            return uri;
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid discourse file URI", e);
        }
    }

    private static HttpURLConnection connect(URI uri) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(12000);
        connection.setRequestProperty("User-Agent", "WhiteRobe-Android");
        return connection;
    }

    private static String readMetadata(String path, JSONObject body) throws Exception {
        HttpURLConnection connection = connect(URI.create(ORIGIN + path));
        try {
            if (body != null) {
                byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "application/json");
                connection.setDoOutput(true);
                connection.setFixedLengthStreamingMode(bytes.length);
                try (java.io.OutputStream out = connection.getOutputStream()) { out.write(bytes); }
            }
            if (connection.getResponseCode() != 200) throw new IOException("Discourse catalogue request failed");
            try (InputStream in = connection.getInputStream(); ByteArrayOutputStream result = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                for (int count; (count = in.read(buffer)) != -1;) {
                    if (count > MAX_METADATA_BYTES - result.size()) throw new IOException("Discourse catalogue response too large");
                    result.write(buffer, 0, count);
                }
                return new String(result.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    static InputStream openAudio(String path) throws IOException {
        HttpURLConnection connection = connect(mediaUri(path));
        try {
            connection.setRequestProperty("Accept", "audio/mpeg");
            if (connection.getResponseCode() != 200) throw new IOException("Discourse download failed");
            String mime = connection.getContentType();
            if (mime == null || !mime.split(";", 2)[0].trim().equalsIgnoreCase("audio/mpeg")) {
                throw new IOException("Expected an MP3 discourse");
            }
            long length = connection.getContentLengthLong();
            if (length == 0 || length > MAX_AUDIO_BYTES) throw new IOException("Unexpected discourse file size");
            return checkedAudio(connection.getInputStream(), length, connection::disconnect);
        } catch (IOException | RuntimeException e) {
            connection.disconnect();
            throw e;
        }
    }

    static InputStream checkedAudio(InputStream body, long length, Runnable disconnect) {
        return new FilterInputStream(body) {
            private long received;

            private int count(int count) throws IOException {
                if (count == -1) {
                    if (received == 0 || (length >= 0 && received != length)) throw new IOException("Incomplete discourse download");
                } else {
                    received += count;
                    if (received > MAX_AUDIO_BYTES || (length >= 0 && received > length)) throw new IOException("Discourse exceeds expected size");
                }
                return count;
            }

            @Override public int read() throws IOException {
                int value = in.read();
                count(value == -1 ? -1 : 1);
                return value;
            }

            @Override public int read(byte[] buffer, int offset, int limit) throws IOException {
                return count(in.read(buffer, offset, limit));
            }

            @Override public void close() throws IOException {
                try { super.close(); } finally { disconnect.run(); }
            }
        };
    }
}
