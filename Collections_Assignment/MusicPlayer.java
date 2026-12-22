package com.collections.java;

import java.util.LinkedList;

public class MusicPlayer {
    private final LinkedList<String> songs = new LinkedList<>();
    private int current = -1;   

    void addAtBeginning(String song) {
        songs.addFirst(song);
        if (songs.size() == 1) current = 0;
        else current++;         
    }

    void removeFromEnd() {
        if (songs.isEmpty()) {
            System.out.println("Playlist is empty");
            return;
        }
        System.out.println("Removed: " + songs.removeLast());
        if (current >= songs.size()) current = songs.size() - 1;
    }

    void next() {
        if (current < songs.size() - 1) current++;
        showCurrent();
    }

    void previous() {
        if (current > 0) current--;
        showCurrent();
    }

    void showCurrent() {
        System.out.println(current == -1 ? "No song" : "Playing: " + songs.get(current));
    }

    public static void main(String[] args) {
        MusicPlayer player = new MusicPlayer();
        player.addAtBeginning("Song C");
        player.addAtBeginning("Song B");
        player.addAtBeginning("Song A");

        System.out.println("Playlist: " + player.songs);
        player.showCurrent();
        player.previous();
        player.previous();
        player.next();
        player.removeFromEnd();
        System.out.println("Playlist: " + player.songs);
    }
}
