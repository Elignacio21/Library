package com.github.Ignacio.my_Library_In_Spring.DTOs.book;


public enum Genre {
    FICTION,
    NON_FICTION,
    MYSTERY,
    FANTASY,
    SCIENCE_FICTION,
    BIOGRAPHY,
    HISTORY,
    ROMANCE,
    THRILLER,
    EPIC_FANTASY,
    MAGICAL_REALISM,
    SELF_HELP,
    DYSTOPIAN;

    public static boolean isValid(String value){
        for(Genre g : Genre.values()){
            if(g.name().equals(value)){
                return true;
            }
        }
        return false;
    }

}
