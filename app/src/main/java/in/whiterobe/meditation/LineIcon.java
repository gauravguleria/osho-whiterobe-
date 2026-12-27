package in.whiterobe.meditation;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Small consistent stroke icons for navigation and stage cards. */
final class LineIcon extends View {
    private String name;private final int color;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    LineIcon(Context c,String name,int color){super(c);this.name=name;this.color=color;p.setColor(color);p.setStrokeWidth(1.7f);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    void setName(String value){if(!name.equals(value)){name=value;invalidate();}}
    // Material Symbols from the approved Stitch interface, with native vector rendering.
    private int symbol(){
        switch(name){
            case "settings":return R.drawable.symbol_tune;
            case "meditation":return R.drawable.symbol_self_improvement;
            case "moon":return R.drawable.symbol_dark_mode;
            case "sun":return R.drawable.symbol_light_mode;
            case "play":return R.drawable.symbol_play_arrow;
            case "pause":return R.drawable.symbol_pause;
            case "next":return R.drawable.symbol_skip_next;
            case "stop":return R.drawable.symbol_stop;
            case "rewind":return R.drawable.symbol_replay_10;
            case "playing":return R.drawable.symbol_graphic_eq;
            case "circle":return R.drawable.symbol_radio_button_unchecked;
            case "completed":return R.drawable.symbol_check_circle;
            case "back":return R.drawable.symbol_arrow_back;
            case "warning":return R.drawable.symbol_warning;
            case "folder":return R.drawable.symbol_folder_open;
            case "forward":return R.drawable.symbol_arrow_forward;
            case "trash":return R.drawable.symbol_close;
            case "up":return R.drawable.symbol_arrow_upward;
            case "down":return R.drawable.symbol_arrow_downward;
            default:return 0;
        }
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        int res=symbol();
        if(res!=0){android.graphics.drawable.Drawable d=getContext().getDrawable(res).mutate();d.setTint(color);int size=Math.min(getWidth(),getHeight());int x=(getWidth()-size)/2,y=(getHeight()-size)/2;d.setBounds(x,y,x+size,y+size);d.draw(c);return;}
        float size=Math.min(getWidth(),getHeight());c.save();c.translate((getWidth()-size)/2,(getHeight()-size)/2);c.scale(size/24,size/24);
        Path path=new Path();
        switch(name){
            case "circle":c.drawCircle(12,12,8,p);break;
            case "sun":c.drawCircle(12,12,4,p);for(int i=0;i<8;i++){double a=i*Math.PI/4;float x=(float)Math.cos(a),y=(float)Math.sin(a);c.drawLine(12+x*7,12+y*7,12+x*10,12+y*10,p);}break;
            case "moon":path.moveTo(16,3);path.cubicTo(6,4,3,14,10,19);path.cubicTo(15,22,21,17,21,11);path.cubicTo(15,15,9,8,16,3);break;
            case "home":path.moveTo(3,10.5f);path.lineTo(12,3);path.lineTo(21,10.5f);path.moveTo(5.5f,9);path.lineTo(5.5f,21);path.lineTo(18.5f,21);path.lineTo(18.5f,9);path.moveTo(10,21);path.lineTo(10,15);path.lineTo(14,15);path.lineTo(14,21);break;
            case "folder":path.moveTo(3,7);path.quadTo(3,5,5,5);path.lineTo(9,5);path.lineTo(11,7);path.lineTo(19,7);path.quadTo(21,7,21,9);path.lineTo(21,18);path.quadTo(21,20,19,20);path.lineTo(5,20);path.quadTo(3,20,3,18);path.close();break;
            case "history":c.drawCircle(12,12,8.5f,p);path.moveTo(12,7);path.lineTo(12,12);path.lineTo(16,14.5f);break;
            case "settings":c.drawCircle(12,12,5.5f,p);c.drawCircle(12,12,2,p);for(int i=0;i<8;i++){double a=i*Math.PI/4;float x=(float)Math.cos(a),y=(float)Math.sin(a);c.drawLine(12+x*6,12+y*6,12+x*9,12+y*9,p);}break;
            case "music":path.moveTo(9,18);path.lineTo(9,5);path.lineTo(19,3);path.lineTo(19,15.5f);path.moveTo(9,8);path.lineTo(19,6);c.drawOval(4,15.5f,9,20.5f,p);c.drawOval(14,13,19,18,p);break;
            case "headphones":c.drawArc(4,3,20,19,180,180,false,p);c.drawRoundRect(3,11,7,19,2,2,p);c.drawRoundRect(17,11,21,19,2,2,p);break;
            case "book":path.moveTo(12,6);path.quadTo(7,3,3,5);path.lineTo(3,19);path.quadTo(7,17,12,20);path.quadTo(17,17,21,19);path.lineTo(21,5);path.quadTo(17,3,12,6);path.lineTo(12,20);break;
            case "lotus":path.moveTo(12,20);path.cubicTo(6,14,7,8,12,3);path.cubicTo(17,8,18,14,12,20);path.moveTo(12,20);path.cubicTo(5,20,2,15,2,10);path.cubicTo(7,10,9,14,12,20);path.moveTo(12,20);path.cubicTo(19,20,22,15,22,10);path.cubicTo(17,10,15,14,12,20);break;
            case "chevron":path.moveTo(9,6);path.lineTo(15,12);path.lineTo(9,18);break;
            case "check":path.moveTo(5,12);path.lineTo(10,17);path.lineTo(20,6);break;
            case "play":path.moveTo(8,5);path.lineTo(20,12);path.lineTo(8,19);path.close();break;
            case "pause":c.drawLine(8,5,8,19,p);c.drawLine(16,5,16,19,p);break;
            case "stop":c.drawRoundRect(6,6,18,18,1.5f,1.5f,p);break;
            case "next":path.moveTo(4,5);path.lineTo(16,12);path.lineTo(4,19);path.close();c.drawLine(19,5,19,19,p);break;
            case "rewind":path.moveTo(9,5);path.lineTo(2,12);path.lineTo(9,19);path.close();path.moveTo(20,5);path.lineTo(13,12);path.lineTo(20,19);path.close();break;
            case "back":path.moveTo(14,5);path.lineTo(7,12);path.lineTo(14,19);break;
            case "up":path.moveTo(6,14);path.lineTo(12,8);path.lineTo(18,14);break;
            case "down":path.moveTo(6,10);path.lineTo(12,16);path.lineTo(18,10);break;
            case "trash":path.moveTo(4,6);path.lineTo(20,6);path.moveTo(9,6);path.lineTo(9,3);path.lineTo(15,3);path.lineTo(15,6);path.moveTo(6,6);path.lineTo(7,21);path.lineTo(17,21);path.lineTo(18,6);c.drawLine(10,10,10,17,p);c.drawLine(14,10,14,17,p);break;
            case "more":c.drawCircle(5,12,1.1f,p);c.drawCircle(12,12,1.1f,p);c.drawCircle(19,12,1.1f,p);break;
            case "edit":path.moveTo(4,20);path.lineTo(5,15);path.lineTo(17,3);path.lineTo(21,7);path.lineTo(9,19);path.close();path.moveTo(14,6);path.lineTo(18,10);break;
            case "globe":c.drawCircle(12,12,9,p);c.drawOval(8,3,16,21,p);c.drawLine(3,12,21,12,p);break;
            default: c.drawCircle(12,12,8,p);
        }
        c.drawPath(path,p);c.restore();
    }
}
