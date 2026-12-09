package com.tavernquest.exception;

public class MissionNotFoundException extends RuntimeException{
    public MissionNotFoundException(String message){
        super(message);
    }
}
