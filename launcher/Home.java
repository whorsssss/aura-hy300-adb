package local.aura.home;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.Toast;
import java.util.Random;

public class Home extends Activity {
  String[] labels={"YouTube","Lampa","Chrome","AirPlay","Файлы","Play Маркет","Настройки","Меню и HDMI"};
  String[] pkgs={"com.google.android.youtube.tv","top.rootu.lampa","com.android.chrome","com.waxrain.airplaydmr","com.rockchips.mediacenter","com.android.vending","com.android.tv.settings","com.chiptrip.tvlauncher.rk.zx"};
  int selected=1;
  Panel panel;
  public void onCreate(Bundle b){super.onCreate(b);panel=new Panel();setContentView(panel);}
  public void onBackPressed(){selected=1;panel.invalidate();}
  void open(int i){
    try{
      Intent a=getPackageManager().getLaunchIntentForPackage(pkgs[i]);
      if(i==0)a=new Intent(Intent.ACTION_MAIN).setClassName(pkgs[i],"com.google.android.apps.youtube.tv.activity.ShellActivity");
      if(i==7)a=new Intent(Intent.ACTION_MAIN).setClassName(pkgs[i],"com.chiptrip.tvlauncher.activity.HomeActivity");
      if(a==null)throw new Exception();
      startActivity(a.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }catch(Exception e){Toast.makeText(this,"Не удалось открыть "+labels[i],Toast.LENGTH_SHORT).show();}
  }
  public boolean onKeyDown(int k,KeyEvent e){
    switch(k){
      case 19:selected%=4;break;
      case 20:selected=4+selected%4;break;
      case 21:if(selected%4>0)selected--;break;
      case 22:if(selected%4<3)selected++;break;
      case 23:case 66:case 160:if(e.getRepeatCount()==0)open(selected);break;
      case 82:if(e.getRepeatCount()==0)open(7);break;
      default:return super.onKeyDown(k,e);
    }
    panel.invalidate();return true;
  }
  class Panel extends View{
    Paint p=new Paint(3);Path path=new Path();RectF box=new RectF();
    Typeface medium=Typeface.create("sans-serif-medium",0);
    Typeface bold=Typeface.create("sans-serif",1);
    int[] color={0xffdb2037,0xff6543be,0xff164e77,0xff087575};
    int[] glow={0xffff6249,0xffa777ff,0xff318dd3,0xff30c8ba};
    Panel(){super(Home.this);setFocusable(true);}
    int hit(MotionEvent e){
      float x=e.getX()*1024/getWidth()-56,y=e.getY()*600/getHeight();
      if(x<0||x>=912||x%232>=216)return -1;
      return y>=244&&y<=394?(int)x/232:y>=461&&y<=535?4+(int)x/232:-1;
    }
    public boolean onTouchEvent(MotionEvent e){
      int h=hit(e);if(h>=0){selected=h;invalidate();if(e.getAction()==1)open(h);}return true;
    }
    public boolean onHoverEvent(MotionEvent e){int h=hit(e);if(h>=0&&selected!=h){selected=h;invalidate();}return true;}
    void fill(int col){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(col);}
    void stroke(int col,float size){fill(col);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(size);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);}
    void rect(Canvas c,float x,float y,float w,float h,float r){box.set(x,y,x+w,y+h);c.drawRoundRect(box,r,r,p);}
    void text(Canvas c,String s,float x,float y,int size,int col,Typeface t){fill(col);p.setTypeface(t);p.setTextSize(size);c.drawText(s,x,y,p);}
    void poly(Canvas c,float... v){path.reset();path.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)path.lineTo(v[i],v[i+1]);path.close();c.drawPath(path,p);}
    void sky(Canvas c){
      fill(0xff101522);c.drawPaint(p);
      p.setShader(new RadialGradient(761,179,630,new int[]{0xffffb47d,0xffb96778,0xff444167,0xff141c35},new float[]{0,.25f,.59f,1},Shader.TileMode.CLAMP));c.drawRect(0,0,1024,310,p);
      Random rnd=new Random(34);fill(0x80ffffff);for(int i=0;i<85;i++)c.drawCircle(rnd.nextInt(1024),rnd.nextInt(147),rnd.nextFloat()+.25f,p);
      fill(0xffffe2a7);c.drawCircle(761,150,45,p);
      int[] layers={0xff905475,0xff553e63,0xff332e50,0xff191d32};
      for(int j=0;j<4;j++){
        fill(layers[j]);path.reset();path.moveTo(0,330);
        for(int x=0;x<=1024;x+=4){
          double y=156+j*27+25*Math.sin(x*.009+j*3.8)+12*Math.sin(x*.019+j)+5*Math.cos(x*.047+j*7)+rnd.nextFloat()*3;
          if(x>805)y-=(x-805)*.28;
          if(j==0)y+=26;
          path.lineTo(x,(float)y);
        }
        path.lineTo(1024,330);path.close();c.drawPath(path,p);
      }
      fill(0xffffffff);p.setShader(new LinearGradient(0,168,0,324,0x00101522,0xff101522,Shader.TileMode.CLAMP));c.drawRect(0,168,1024,331,p);
    }
    void icon(Canvas c,int i){
      fill(-1);
      if(i==0){rect(c,-30,-20,60,40,10);fill(0xffe53439);poly(c,-6,-10,11,0,-6,10);}
      if(i==1){stroke(-1,3);for(int j=0;j<4;j++)c.drawCircle(0,j*4,26-j*5,p);}
      if(i==2){stroke(-1,3);c.drawCircle(0,0,24,p);box.set(-11,-24,11,24);c.drawOval(box,p);c.drawLine(-23,0,23,0,p);c.drawLine(-20,-11,20,-11,p);c.drawLine(-20,11,20,11,p);}
      if(i==3){stroke(-1,3);path.reset();path.moveTo(-17,14);path.lineTo(-28,14);path.lineTo(-28,-21);path.lineTo(28,-21);path.lineTo(28,14);path.lineTo(17,14);c.drawPath(path,p);fill(-1);poly(c,0,1,17,22,-17,22);}
      stroke(0xffc5ccdf,2);
      if(i==4){poly(c,-12,-10,-3,-10,1,-6,12,-6,12,9,-12,9);c.drawLine(-11,-3,11,-3,p);}
      if(i==5){poly(c,-8,-12,12,0,-8,12);c.drawLine(-7,-11,5,4,p);c.drawLine(-7,11,5,-4,p);}
      if(i==6){c.drawCircle(0,0,9,p);c.drawCircle(0,0,3,p);for(int n=0;n<8;n++){c.drawLine(0,-10,0,-13,p);c.rotate(45);}}
      if(i==7){for(int x=-10;x<=1;x+=12)for(int y=-10;y<=1;y+=12)rect(c,x,y,8,8,1);}
    }
    public void onDraw(Canvas c){
      c.save();c.scale(getWidth()/1024f,getHeight()/600f);sky(c);
      text(c,"A U R A",56,76,27,-1,bold);
      text(c,"Приложения",56,220,21,-1,medium);
      text(c,"Быстрый доступ",56,442,19,0xffc7ccdc,medium);
      for(int i=0;i<8;i++){
        c.save();c.translate(56+i%4*232,i<4?244:461);int h=i<4?150:74;
        if(i==selected){stroke(-1,4);rect(c,-6,-6,228,h+12,22);}
        fill(i==selected?0xff39455f:0xff222a3d);
        if(i<4)p.setShader(new LinearGradient(12,150,210,-15,color[i],glow[i],Shader.TileMode.CLAMP));
        rect(c,0,0,216,h,16);
        if(i<4){
          c.save();c.translate(108,59);icon(c,i);c.restore();
          p.setTypeface(medium);p.setTextSize(23);text(c,labels[i],108-p.measureText(labels[i])/2,123,23,-1,medium);
        }else{
          c.save();c.translate(32,37);icon(c,i);c.restore();text(c,labels[i],57,44,19,-1,medium);
        }
        c.restore();
      }
      c.restore();
    }
  }
}
