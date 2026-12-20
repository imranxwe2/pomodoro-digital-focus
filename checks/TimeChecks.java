package dev.sprig.focus;

public class TimeChecks {
    public static void main(String[] args){
        for(int m=1;m<=120;m++){
            double theta=Math.PI*m/60;
            if(Time.minutes(Math.sin(theta),-Math.cos(theta))!=m)throw new AssertionError(m);
        }
        if(Time.minutes(0,-1)!=120 || Time.minutes(.0001,-1)!=1) throw new AssertionError("seam");
        if(!Time.display(1).equals("00:01") || !Time.display(0).equals("00:00")
            || !Time.display(7200000).equals("120:00") || !Time.display(60001).equals("01:01"))
            throw new AssertionError("format");
        if(Time.left(1500,2000,1100)!=900 || Time.left(1500,2000,0)!=1500
            || Time.left(1500,2000,2100)!=0) throw new AssertionError("deadline");
        System.out.println("All 120 dial positions, boundary, formatting and deadline checks passed.");
    }
}
