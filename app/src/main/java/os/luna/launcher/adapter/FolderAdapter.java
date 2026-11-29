package os.luna.launcher.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import os.luna.launcher.R;
import os.luna.launcher.data.AppRepository;
import os.luna.launcher.model.AppInfo;

/** Grid of the apps inside one folder, shown in FolderActivity. Tapping an icon removes it. */
public final class FolderAdapter extends RecyclerView.Adapter<FolderAdapter.ViewHolder> {

    public interface Listener {
        void onRemove(String packageName);
    }

    private final List<String> packageNames;
    private final AppRepository repository;
    private final Listener listener;

    public FolderAdapter(List<String> packageNames, AppRepository repository, Listener listener) {
        this.packageNames = packageNames;
        this.repository = repository;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app_home, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String pkg = packageNames.get(position);
        AppInfo app = repository.findByPackage(pkg);
        holder.label.setText(app != null ? app.label : pkg);
        holder.icon.setImageDrawable(app != null ? app.icon : null);
        holder.itemView.setOnClickListener(v -> listener.onRemove(pkg));
    }

    @Override
    public int getItemCount() {
        return packageNames.size();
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
