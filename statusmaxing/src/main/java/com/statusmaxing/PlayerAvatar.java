package com.statusmaxing;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.*;
import javafx.scene.paint.Color;
import javafx.animation.AnimationTimer;
/** Displays rank artwork and animated money at the highest rank. */
public class PlayerAvatar extends Canvas {
    private final Image[] art=new Image[5];
    private Image portrait;
    private int rank=1;
    private String skin="#b98258";
    private double elapsed;
    private final AnimationTimer rain=new AnimationTimer(){
        private long start;
        @Override public void handle(long now){if(start==0)start=now; elapsed=(now-start)/1e9;draw();}
    };
    /**
     * Creates the character canvas and loads rank artwork.
     */
    public PlayerAvatar(){super(300,240); for(int i=0;i<5;i++)art[i]=new Image(getClass().getResourceAsStream(i==2?"/grinding.png":"/rank"+(i+1)+".png"));sceneProperty().addListener((o,a,b)->animate());draw();}
    /**
     * Converts a character rank into its numeric level.
     * @param standing player rank name
     * @return character level from one to five
     */
    public static int level(String standing){switch(standing){case "BROKE NPC":return 1;case "SIDE QUEST":return 2;case "GRINDING":return 3;case "HIGH ROLLER":return 4;case "FINAL BOSS":return 5;default:throw new IllegalArgumentException("Unknown rank");}}
    /**
     * Updates character artwork, skin tone and animation.
     * @param standing player rank name
     * @param tone selected skin tone color
     */
    public void update(String standing,String tone){rank=level(standing);skin=tone;portrait=tinted(art[rank-1]);draw();animate();}
    private Image tinted(Image source) {
        if (skin.equals("#b98258")) return source;
        int w=(int)source.getWidth(), h=(int)source.getHeight();
        PixelReader reader=source.getPixelReader();
        WritableImage result=new WritableImage(reader,w,h);
        PixelWriter writer=result.getPixelWriter();
        double factor=skin.equals("#e9bd97")?1.18:0.68;
        for(int y=0;y<h;y++) for(int x=0;x<w;x++) {
            double u=x/(double)w,v=y/(double)h;
            boolean face=rank==3 ? u>.40&&u<.63&&v>.22&&v<.48 : u>.37&&u<.60&&v>.10&&v<.34;
            if(!face) continue;
            Color c=reader.getColor(x,y);
            if(c.getRed()>c.getGreen()*1.15 && c.getGreen()>c.getBlue()*1.25 && c.getRed()>.35)
                writer.setColor(x,y,Color.color(Math.min(1,c.getRed()*factor),Math.min(1,c.getGreen()*factor),Math.min(1,c.getBlue()*factor)));
        }
        return result;
    }
    private void animate(){if(rank==5 && getScene()!=null)rain.start();else rain.stop();}
    private void draw(){GraphicsContext g=getGraphicsContext2D();g.setImageSmoothing(false);g.setFill(Color.web("#090e0b"));g.fillRect(0,0,300,240);Image im=portrait==null?art[rank-1]:portrait;double scale=Math.max(300/im.getWidth(),240/im.getHeight());double w=im.getWidth()*scale,h=im.getHeight()*scale;g.drawImage(im,(300-w)/2,(240-h)/2,w,h);
        if(rank==5){for(int i=0;i<10;i++){double x=8+(i*53)%275+Math.sin(elapsed*2+i)*7,y=(i*37+elapsed*(30+i*3))%270-15;g.save();g.translate(x,y);g.rotate(Math.sin(elapsed+i)*22);g.setFill(Color.web("#276e39"));g.fillRect(0,0,21,11);g.setStroke(Color.web("#a4ef86"));g.strokeRect(2,2,17,7);g.setFill(Color.web("#a4ef86"));g.fillOval(8,3,5,5);g.restore();}}
    }
}

