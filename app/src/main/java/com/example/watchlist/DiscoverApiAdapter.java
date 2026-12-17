package com.example.watchlist;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import java.util.List;

/**
 * Adapter displaying movie and series results fetched from external REST APIs,
 * with poster thumbnails and an inline "+ Watchlist" database save action.
 */
public class DiscoverApiAdapter extends ArrayAdapter<Media> {

    public interface OnAddClickListener {
        void onAddClick(Media media);
    }

    private final DatabaseHelper dbHelper;
    private final OnAddClickListener addClickListener;

    public DiscoverApiAdapter(@NonNull Context context,
                              @NonNull List<Media> items,
                              @NonNull DatabaseHelper dbHelper,
                              @NonNull OnAddClickListener addClickListener) {
        super(context, 0, items);
        this.dbHelper = dbHelper;
        this.addClickListener = addClickListener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_api_media, parent, false);
        }

        Media item = getItem(position);
        ImageView ivPoster = convertView.findViewById(R.id.ivApiPoster);
        TextView tvTitle = convertView.findViewById(R.id.tvApiTitle);
        TextView tvMeta = convertView.findViewById(R.id.tvApiMeta);
        RatingBar rbRating = convertView.findViewById(R.id.rbApiRating);
        TextView tvSynopsis = convertView.findViewById(R.id.tvApiSynopsis);
        Button btnAdd = convertView.findViewById(R.id.btnAddFromApi);

        if (item != null) {
            ImageLoader.loadInto(ivPoster, item.getPosterUrl(), R.drawable.ic_default_poster);
            tvTitle.setText(item.getTitle());
            tvMeta.setText(item.getType() + " • " + item.getGenre() + " • " + item.getReleaseDate());
            rbRating.setRating(item.getRating());
            tvSynopsis.setText(item.getSynopsis());

            boolean alreadySaved = dbHelper.existsMediaByTitleAndType(item.getTitle(), item.getType());
            if (alreadySaved) {
                btnAdd.setText(R.string.btn_added_watchlist);
                btnAdd.setEnabled(false);
                btnAdd.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.status_completed));
            } else {
                btnAdd.setText(R.string.btn_add_watchlist);
                btnAdd.setEnabled(true);
                btnAdd.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.primary_color));
                btnAdd.setOnClickListener(v -> addClickListener.onAddClick(item));
            }
        }

        return convertView;
    }
}
