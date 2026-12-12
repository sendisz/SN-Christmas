package me.sendisz.snchristmas.Calendar.Values;

public class Calendar {

    private int n;
    private dayValues[] DV;

    public Calendar(){
        n=0;
        DV=new dayValues[100];
    }

    public void addDay(dayValues dv){DV[n]=dv;n++;}
    public dayValues getDay(int i){return DV[i];}
    public dayValues findDay(int day){
        for (int i=0; i<n; i++) if (DV[i].getDay()==day) return DV[i];
        return null;
    }
    public int getN(){return n;}

}
