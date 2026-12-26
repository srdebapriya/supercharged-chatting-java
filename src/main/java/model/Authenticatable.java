package model;

public interface Authenticatable {
    boolean verifyPassword(String attempt);
}