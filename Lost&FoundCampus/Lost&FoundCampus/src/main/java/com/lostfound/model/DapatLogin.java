package com.lostfound.model;
public interface DapatLogin {
    boolean login(String email, String password);
    void logout();
}
