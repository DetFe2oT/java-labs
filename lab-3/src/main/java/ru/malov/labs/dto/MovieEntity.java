package ru.malov.labs.dto;

public class MovieEntity {

    private Integer id;

    private String title;

    private double rating;

    public MovieEntity(String title, double rating) {
        this.title = title;
        this.rating = rating;
    }

    public MovieEntity(Integer id, String title, double rating) {
        this.id = id;
        this.title = title;
        this.rating = rating;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    @Override
    public String toString() {
        return "MovieEntity{id=%s, title='%s', rating=%s}".formatted(id, title, rating);
    }
}
