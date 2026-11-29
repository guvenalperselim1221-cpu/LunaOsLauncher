package os.luna.launcher.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.List;

import os.luna.launcher.R;
import os.luna.launcher.data.AppRepository;
import os.luna.launcher.model.AppInfo;
import os.luna.launcher.model.FolderInfo;
import os.luna.launcher.model.HomeItem;

/**
 * Backs the home-screen grid. Drag reordering is driven externally by an
 * ItemTouchHelper calling {@link #onItemMove}; this class only owns the data
 * and view binding, not gesture detection.
 */
public final class HomeAdapter extends RecyclerView.Adapter<HomeAdapter.ViewHolder> {

    public interface Listener {
        void onAppClick(String packageName);
        void onFolderClick(FolderInfo folder);
        void onItemLongClick(int position, HomeItem item, View anchor);
        void onOrderChanged(List<HomeItem> newOrder);
    }

    private final List<HomeItem> items;
    private final AppRepository repository;
    private final Listener listener;

    public HomeAdapter(List<HomeItem> items, AppRepository repository, Listener listener) {
        this.items = items;
        this.repository = repository;
        this.listener = listener;
    }

    public List<HomeItem> getItems() {
        return items;
    }

    public void replaceAll(List<HomeItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    /** Called by the ItemTouchHelper callback while the user drags an icon. */
    public void onItemMove(int from, int to) {
        Collections.swap(items, from, to);
        notifyItemMoved(from, to);
    }

    /** Called once the drag gesture ends, so we persist exactly once, not per-frame. */
    public void commitOrder() {
        listener.onOrderChanged(items);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app_home, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HomeItem item = items.get(position);

        if (item.type == HomeItem.Type.APP) {
            AppInfo app = repository.findByPackage(item.appPackageName);
            holder.label.setText(app != null ? app.label : item.appPackageName);
            holder.icon.setImageDrawable(app != null ? app.icon : null);
        } else {
            holder.label.setText(item.folder.name);
            holder.icon.setImageResource(R.drawable.ic_folder);
        }

        holder.itemView.setOnClickListener(v -> {
            if (item.type == HomeItem.Type.APP) listener.onAppClick(item.appPackageName);
            else listener.onFolderClick(item.folder);
        });

        holder.itemView.setOnLongClickListener(v -> {
            listener.onItemLongClick(holder.getBindingAdapterPosition(), item, v);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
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
