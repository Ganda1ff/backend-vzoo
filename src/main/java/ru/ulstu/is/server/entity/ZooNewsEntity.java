package ru.ulstu.is.server.entity;
import jakarta.persistence.*;
@Entity
@Table(name = "zoo_news")
public class ZooNewsEntity extends BaseEntity {
    private String title;
    @Column(length = 2048)
    private String text;
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}
