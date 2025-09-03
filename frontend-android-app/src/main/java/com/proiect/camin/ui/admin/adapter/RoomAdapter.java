package com.proiect.camin.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import com.proiect.camin.model.Room;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {
    
    private List<Room> rooms;
    private OnRoomClickListener onRoomClickListener;
    private OnRoomDeleteListener onRoomDeleteListener;
    
    public interface OnRoomClickListener {
        void onRoomClick(Room room);
    }
    
    public interface OnRoomDeleteListener {
        void onRoomDelete(Room room);
    }
    
    public RoomAdapter(List<Room> rooms, OnRoomClickListener onRoomClickListener, OnRoomDeleteListener onRoomDeleteListener) {
        this.rooms = rooms;
        this.onRoomClickListener = onRoomClickListener;
        this.onRoomDeleteListener = onRoomDeleteListener;
    }
    
    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = rooms.get(position);
        holder.bind(room);
    }
    
    @Override
    public int getItemCount() {
        return rooms.size();
    }
    
    class RoomViewHolder extends RecyclerView.ViewHolder {
        private TextView tvRoomName;
        private TextView tvRoomCapacity;
        private TextView tvRoomStatus;
        private ImageButton btnEdit;
        private ImageButton btnDelete;
        
        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tvRoomName);
            tvRoomCapacity = itemView.findViewById(R.id.tvRoomCapacity);
            tvRoomStatus = itemView.findViewById(R.id.tvRoomStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
        
        public void bind(Room room) {
            tvRoomName.setText(room.getName());
            tvRoomCapacity.setText("Capacitate: " + room.getCapacity() + " persoane");
            
            // Show detailed occupancy instead of binary status
            Integer bedsOccupied = room.getBedsOccupied();
            Integer capacity = room.getCapacity();
            
            if (bedsOccupied != null && capacity != null) {
                if (bedsOccupied == 0) {
                    tvRoomStatus.setText("Libera (" + bedsOccupied + "/" + capacity + ")");
                    tvRoomStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_green_dark));
                } else if (bedsOccupied >= capacity) {
                    tvRoomStatus.setText("Ocupata complet (" + bedsOccupied + "/" + capacity + ")");
                    tvRoomStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_red_dark));
                } else {
                    tvRoomStatus.setText("Partial ocupata (" + bedsOccupied + "/" + capacity + ")");
                    tvRoomStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_orange_dark));
                }
            } else {
                // Fallback to old binary status if detailed info not available
                if (room.isOccupied()) {
                    tvRoomStatus.setText("Ocupata");
                    tvRoomStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_red_dark));
                } else {
                    tvRoomStatus.setText("Libera");
                    tvRoomStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_green_dark));
                }
            }
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (onRoomClickListener != null) {
                    onRoomClickListener.onRoomClick(room);
                }
            });
            
            btnEdit.setOnClickListener(v -> {
                if (onRoomClickListener != null) {
                    onRoomClickListener.onRoomClick(room);
                }
            });
            
            btnDelete.setOnClickListener(v -> {
                if (onRoomDeleteListener != null) {
                    onRoomDeleteListener.onRoomDelete(room);
                }
            });
        }
    }
}
