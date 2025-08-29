package javaStudy;

import java.util.Random;

public class cat {
	 private int HUNGER=0;
	 private int CLEAN=100;
	 private int HAPPY=100;
	 private int FATIGUE=0;
	 private int HEALTH=10;
	 public int coin=200;
	 public int tf;
	 Random rng = new Random();
	 static boolean fifty(Random r) { return r.nextBoolean(); }
	
	 public cat(){}
	 
	    public void tick() {
	        
	    	if(HUNGER<97) {if (fifty(rng)) HUNGER+=4;}else HUNGER=100; 
	    	if(CLEAN>3) {if (fifty(rng)) CLEAN-=3;}else CLEAN=0; 
	    	if(HAPPY>3) {if (fifty(rng)) { HAPPY-=3;}}else HAPPY=0; 
	    	if(FATIGUE<97) {if (fifty(rng)) FATIGUE+=4;}else FATIGUE=100; 
	    	if(HEALTH>2) {if (fifty(rng)) HEALTH-=2;}else HEALTH=0;
		}
	  
	    public int getHUNGER() {return HUNGER;}
	    public int getCLEAN() {return CLEAN;}
	    public int getHAPPY() {return HAPPY;}
	    public int getFATIGUE() {return FATIGUE;}
	    public int getHEALTH() {return HEALTH;}
	    public int getCOIN() {return coin;}
	    public int getTF() {return tf;}
	    
	    public void feed(){if(coin>=20) {if(HUNGER<25){HUNGER=0;coin-=20;tf=1;} else{HUNGER-=25;coin-=20;tf=1;}}else{tf=0;}}
	    public void play(){if(HAPPY>70){HAPPY=100;} else{HAPPY+=30;}}
	    public void sleep(){if(FATIGUE<40){FATIGUE=0;} else{FATIGUE-=40;}}
	    public void heal(){if(coin>=50) {if(HEALTH>70){HEALTH=100;coin-=50;tf=1;} else{HEALTH+=30;coin-=50;tf=1;}}else{tf=0;}}
	    public void bath(){if(CLEAN>80){CLEAN=100;} else{CLEAN+=20;}}
	    public void work(){coin+=70;}
	    
	    
	    }
	    

