package com.amin.listings.repository;

import com.amin.listings.model.Listing;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

@Repository
public class JsonListingRepository implements ListingRepository {

    private final List<Listing> listings;

    // Spring injects its configured mapper; the file is read once, at startup
    public JsonListingRepository(ObjectMapper mapper) {
        this.listings = load(mapper);
    }

    private static List<Listing> load(ObjectMapper mapper) {
        try (InputStream in = new ClassPathResource("sample_listings.json").getInputStream()) {
            // TypeReference keeps the generic type List<Listing> at runtime
            List<Listing> loaded = mapper.readValue(in, new TypeReference<>() {});
            return List.copyOf(loaded);   // unmodifiable, safe to share between requests
        } catch (IOException e) {
            // fail fast: the app is useless without data
            throw new UncheckedIOException("Could not load sample_listings.json", e);
        }
    }

    @Override
    public List<Listing> findAll() {
        return listings;
    }
}