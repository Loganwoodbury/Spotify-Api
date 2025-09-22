package org.example;

import org.example.services.DadJokeService;
import org.example.services.SpotifyService;
import se.michaelthelin.spotify.model_objects.specification.Artist;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Let's tell a joke");
        DadJokeService jokeService = new DadJokeService();
        System.out.println(jokeService.getDadJoke());
        System.out.println("Welcome to my music app - let's find some music!");

        Scanner userInput = new Scanner(System.in);

        System.out.print("Enter artist's name: ");
        String artistName = userInput.nextLine();

        SpotifyService spotifyService = new SpotifyService();
        Artist artist = spotifyService.getArtist(artistName);

        System.out.println(artist);
        System.out.println(artist.getId() + " - " + artistName);

    }
}