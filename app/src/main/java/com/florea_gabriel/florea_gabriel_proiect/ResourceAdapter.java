package com.florea_gabriel.florea_gabriel_proiect;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RatingBar;
import android.widget.TextView;

import java.util.List;

public class ResourceAdapter extends ArrayAdapter<ResourceItem> {

    private final Context context;
    private final List<ResourceItem> items;

    public ResourceAdapter(Context context, List<ResourceItem> items) {
        super(context, R.layout.list_item_resource, items);
        this.context = context;
        this.items = items;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_item_resource, parent, false);
            holder = new ViewHolder();
            holder.tvTitle = convertView.findViewById(R.id.tvResourceTitle);
            holder.tvDescription = convertView.findViewById(R.id.tvResourceDescription);
            holder.tvCategory = convertView.findViewById(R.id.tvResourceCategory);
            holder.ratingBar = convertView.findViewById(R.id.rbResourceRating);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        ResourceItem item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvDescription.setText(item.getDescription());
        holder.tvCategory.setText(item.getCategory());
        holder.ratingBar.setRating(item.getRating());

        // Accesibilitate pentru TalkBack
        String contentDesc = item.getTitle() + ", " + item.getCategory() + ", rating " + item.getRating() + " din 5";
        convertView.setContentDescription(contentDesc);

        return convertView;
    }

    static class ViewHolder {
        TextView tvTitle;
        TextView tvDescription;
        TextView tvCategory;
        RatingBar ratingBar;
    }
}
