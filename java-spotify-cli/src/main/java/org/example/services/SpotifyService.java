package org.example.services;

import org.apache.hc.core5.http.ParseException;
import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;
import se.michaelthelin.spotify.model_objects.credentials.ClientCredentials;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.Paging;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.requests.authorization.client_credentials.ClientCredentialsRequest;
import se.michaelthelin.spotify.requests.data.search.simplified.SearchArtistsRequest;

import java.io.IOException;
import java.net.URI;

public class SpotifyService {

    private final String API_URL = "https://api.spotify.com/v1/";
    private final String CLIENT_ID = "83366312f8aa49a6a017f4725f23ba57";
    private final String CLIENT_SECRET = "fddb3c01382e49589c7204d1de0b183e";

    SpotifyApi spotifyApi = new SpotifyApi.Builder()
            .setClientId(CLIENT_ID)
            .setClientSecret(CLIENT_SECRET)
            .setRedirectUri(URI.create("https://localhost:9000/login"))
            .build();

    private final ClientCredentialsRequest CLIENT_CREDENTIAL_REQUEST =
            spotifyApi.clientCredentials().build();

    public SpotifyService(){
        try {
            ClientCredentials credentials = CLIENT_CREDENTIAL_REQUEST.execute();
            spotifyApi.setAccessToken(credentials.getAccessToken());
        }catch (IOException | ParseException | SpotifyWebApiException e){
            System.out.println("Error getting client credentials");
            System.exit(1);//end program gracefully
        }
    }

    public Artist getArtist(String artistName){
        System.out.println(artistName);
        SearchArtistsRequest searchArtistsRequest = spotifyApi.searchArtists(artistName).build();
        try {
            final Paging<Artist> artistPaging = searchArtistsRequest.execute();
            return artistPaging.getItems()[0];
        }catch (IOException | ParseException | SpotifyWebApiException e){
            System.out.println( "Error: " + e.getMessage());
        }
        return null;
    }

    public Track getArtistTracks(String artistId){
        return null;
    }
}
