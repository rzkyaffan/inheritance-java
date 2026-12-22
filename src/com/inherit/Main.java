package com.inherit;

//Inheritance adalah hubungan is - a

public class Main{
    public static void main(String[] args){
        
        Hero hero1 = new Hero();
        hero1.name = "Cucup";
        hero1.show();

        HeroStrength hero2 = new HeroStrength();
        hero2.name = "Laksono tonpo busono";
        hero2.show();

        HeroIntelligent hero3 = new HeroIntelligent();
        hero3.name = "Jowoki";
        hero3.show();
    }
}