package com.xmail.campaign_service.exception.custom;

public class DateOfStartException extends RuntimeException{

public DateOfStartException(){
    super("Date of start can't be after date of end");
}

}
