package com.tavernquest.exception;

public class MissionAlreadyCompletedException extends RuntimeException{
    public MissionAlreadyCompletedException(String message){
        super(message);
    }
}
