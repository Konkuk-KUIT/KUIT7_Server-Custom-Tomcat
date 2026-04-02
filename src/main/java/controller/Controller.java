package controller;

import refactor.HttpRequest;
import refactor.HttpResponse;

public interface Controller {
    void execute (HttpRequest request, HttpResponse response) throws Exception;
}
