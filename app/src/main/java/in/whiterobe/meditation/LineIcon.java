package in.whiterobe.meditation;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Small consistent stroke icons for navigation and stage cards. */
final class LineIcon extends View {
    private final String name;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    LineIcon(Context c,String name,int color){super(c);this.name=name;p.setColor(color);p.setStrokeWidth(1.7f);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);float size=Math.min(getWidth(),getHeight());c.save();c.translate((getWidth()-size)/2,(getHeight()-size)/2);c.scale(size/24,size/24);
        Path path=new Path();
        switch(name){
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
            case "globe":c.drawCircle(12,12,9,p);c.drawOval(8,3,16,21,p);c.drawLine(3,12,21,12,p);break;
            default: c.drawCircle(12,12,8,p);
        }
        c.drawPath(path,p);c.restore();
    }
}
