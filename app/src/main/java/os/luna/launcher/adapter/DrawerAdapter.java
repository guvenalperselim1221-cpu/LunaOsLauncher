package os.luna.launcher.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import os.luna.launcher.R;
import os.luna.launcher.model.AppInfo;

public final class DrawerAdapter extends RecyclerView.Adapter<DrawerAdapter.ViewHolder> implements Filterable {

    public interface Listener {
        void onAppClick(AppInfo app);
        void onAppLongClick(AppInfo app, View anchor);
    }

    private final List<AppInfo> fullList;
    private List<AppInfo> shown;
    private final Listener listener;

    public DrawerAdapter(List<AppInfo> apps, Listener listener) {
        this.fullList = apps;
        this.shown = new ArrayList<>(apps);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app_drawer, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppInfo app = shown.get(position);
        holder.label.setText(app.label);
        holder.icon.setImageDrawable(app.icon);
        holder.itemView.setOnClickListener(v -> listener.onAppClick(app));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onAppLongClick(app, v);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return shown.size();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                List<AppInfo> result = new ArrayList<>();
                String query = constraint == null ? "" : constraint.toString().trim().toLowerCase();
                if (query.isEmpty()) {
                    result.addAll(fullList);
                } else {
                    for (AppInfo app : fullList) {
                        if (app.label.toLowerCase().contains(query)) result.add(app);
                    }
                }
                FilterResults results = new FilterResults();
                results.values = result;
                return results;
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void publishResults(CharSequence constraint, FilterResults results) {
                shown = (List<AppInfo>) results.values;
                notifyDataSetChanged();
            }
        };
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView label;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.icon);
            label = itemView.findViewById(R.id.label);
        }
    }
}
