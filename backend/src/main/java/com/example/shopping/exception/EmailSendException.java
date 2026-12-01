package com.example.shopping.exception;

public class EmailSendException extends ShoppingException {
  public EmailSendException(Throwable cause) {
    super("Could not send the email. Please try again later.", cause);
  }
}