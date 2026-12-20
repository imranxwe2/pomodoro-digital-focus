package dev.sprig.focus;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.*;

final class Dial extends View {
    final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Drawable logo;
    final MainActivity owner;
    boolean editable;
    float progress;
    String label;
    String caption;
    public Dial(android.content.Context a){
        super(a);
        owner=(MainActivity)a;
        logo=a.getDrawable(R.drawable.sprout);
        setFocusable(true);
    }
    void render(long ms, long total, String mode,boolean edit){
        progress=ms/(float)total;
        label=Time.display(ms);
        caption=mode;
        editable=edit;
        setContentDescription(mode+" "+label);
        invalidate();
    }
    protected void onDraw(Canvas canvas){
        float unit=Math.min(getWidth(),getHeight())/300f;
        canvas.translate(getWidth()/2f,getHeight()/2f);
        canvas.scale(unit,unit);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(16);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(0xffdcece4);
        canvas.drawCircle(0,0,131,paint);
        paint.setColor(MainActivity.GREEN);
        canvas.drawArc(-131,-131,131,131,-90,360*progress,false,paint);
        paint.setStyle(Paint.Style.FILL);
        for(int i=0;i<24;i++){
            paint.setColor(0xffa7c4b9);
            canvas.drawCircle(0,-111,i%3==0?2.4f:1.2f,paint);
            canvas.rotate(15);
        }
        canvas.save();
        canvas.rotate(360*progress);
        paint.setColor(0xffff8467);
        canvas.drawCircle(0,-131,13,paint);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(0,-131,5,paint);
        canvas.restore();
        logo.setBounds(-28,-89,28,-33);
        logo.draw(canvas);
        paint.setColor(MainActivity.INK);
        paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(label.length()>5?52:64);
        canvas.drawText(label,0,28,paint);
        paint.setTextSize(14);
        paint.setColor(MainActivity.GREEN);
        canvas.drawText(caption,0,62,paint);
    }
    @Override public boolean performClick(){return super.performClick();}
    @Override public boolean onTouchEvent(MotionEvent e){
        if(!editable) return false;
        if(e.getAction()==MotionEvent.ACTION_UP) performClick();
        float x=e.getX()-getWidth()/2f,y=e.getY()-getHeight()/2f;
        if(e.getAction()==MotionEvent.ACTION_DOWN && Math.hypot(x,y)<Math.min(getWidth(),getHeight())*.31) return false;
        getParent().requestDisallowInterceptTouchEvent(true);
        if(e.getAction()!=MotionEvent.ACTION_CANCEL) owner.change(Time.minutes(x,y));
        return true;
    }
}

