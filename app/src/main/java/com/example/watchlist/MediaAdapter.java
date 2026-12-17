package com.example.watchlist;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import java.util.List;

/*
- Projet        : Watchlist - Application mobile de gestion des films et séries
- Fichier       : MediaAdapter.java
- Description   : ArrayAdapter personnalisé pour afficher les films et séries
- Responsable(s):
- - BARAOUZE Khadija
- - TEGHLAOUI Sara
 */
public class MediaAdapter extends ArrayAdapter<Media> {

    public MediaAdapter(@NonNull Context context, @NonNull List<Media> items) {
        super(context, 0, items);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_media, parent, false);
        }

        Media item = getItem(position);
        ImageView ivPoster = convertView.findViewById(R.id.ivItemPoster);
        TextView tvTitle = convertView.findViewById(R.id.tvItemTitle);
        TextView tvMeta = convertView.findViewById(R.id.tvItemMeta);
        TextView tvStatus = convertView.findViewById(R.id.tvItemStatus);
        RatingBar rbRating = convertView.findViewById(R.id.rbItemRating);

        if (item != null) {
            ImageLoader.loadInto(ivPoster, item.getPosterUrl(), R.drawable.ic_default_poster);
            String favStar = item.isFavorite() ? " ★" : "";
            tvTitle.setText(item.getTitle() + favStar);
            tvMeta.setText(item.getType() + " • " + item.getGenre() + " • " + item.getReleaseDate());
            tvStatus.setText(item.getStatus());
            rbRating.setRating(item.getRating());

            int colorRes;
            if (getContext().getString(R.string.status_completed).equals(item.getStatus())) {
                colorRes = R.color.status_completed;
            } else if (getContext().getString(R.string.status_watching).equals(item.getStatus())) {
                colorRes = R.color.status_watching;
            } else {
                colorRes = R.color.status_to_watch;
            }
            tvStatus.setTextColor(ContextCompat.getColor(getContext(), colorRes));
        }

        return convertView;
    }
}