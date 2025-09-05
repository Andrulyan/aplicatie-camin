package com.proiect.camin.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.content.Context;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import com.proiect.camin.model.Room;
import com.proiect.camin.services.AdminService;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {
    
    private List<Room> rooms;
    private OnRoomClickListener onRoomClickListener;
    private OnRoomDeleteListener onRoomDeleteListener;
    private AdminService adminService;
    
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
            // Use fallback name if room name is null or empty
            String displayName = (room.getName() == null || room.getName().trim().isEmpty()) 
                ? "(fără nume) – " + room.getDormName() + " – cap:" + room.getCapacity() + " – " + 
                  (room.getBedsOccupied() != null ? room.getBedsOccupied() : 0) + "/" + room.getCapacity()
                : room.getName();
            tvRoomName.setText(displayName);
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
            
            // Add long click to show room occupants details
            itemView.setOnLongClickListener(v -> {
                showRoomDetails(room);
                return true;
            });
            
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
        
        private void showRoomDetails(Room room) {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(itemView.getContext());
            builder.setTitle("Detalii Cameră " + room.getName());
            
            StringBuilder details = new StringBuilder();
            details.append("Camin: ").append(room.getDormName() != null ? room.getDormName() : "N/A").append("\n");
            details.append("Capacitate: ").append(room.getCapacity()).append(" persoane\n");
            
            Integer bedsOccupied = room.getBedsOccupied() != null ? room.getBedsOccupied() : 0;
            details.append("Ocupate: ").append(bedsOccupied).append("/").append(room.getCapacity()).append("\n");
            
            if (room.getGenderPolicy() != null) {
                String genderText = room.getGenderPolicy().equals("MALE") ? "Bărbați" : "Femei";
                details.append("Politică gen: ").append(genderText).append("\n");
            }
            
            String status = bedsOccupied == 0 ? "Liberă" :
                           bedsOccupied >= room.getCapacity() ? "Ocupată complet" : "Parțial ocupată";
            details.append("Status: ").append(status).append("\n\n");
            
            details.append("Se încarcă ocupanții din backend...");
            
            builder.setMessage(details.toString());
            builder.setPositiveButton("OK", null);
            
            if (bedsOccupied > 0) {
                builder.setNeutralButton("Vezi Ocupanții Reali", (dialog, which) -> {
                    loadAndShowRealOccupants(room);
                });
            }
            
            builder.show();
        }
        
        private void loadAndShowRealOccupants(Room room) {
            // Show loading dialog
            android.app.AlertDialog loadingDialog = new android.app.AlertDialog.Builder(itemView.getContext())
                    .setTitle("Se încarcă ocupanții...")
                    .setMessage("Obținere date din backend...")
                    .setCancelable(false)
                    .create();
            loadingDialog.show();
            
            // Get AdminService instance
            com.proiect.camin.services.AdminService adminService = 
                new com.proiect.camin.services.AdminService(itemView.getContext());
            
            adminService.getRoomOccupants(room.getId(), new com.proiect.camin.services.AdminService.AdminCallback<java.util.List<com.proiect.camin.model.dto.RoomOccupantDto>>() {
                @Override
                public void onSuccess(java.util.List<com.proiect.camin.model.dto.RoomOccupantDto> occupants) {
                    loadingDialog.dismiss();
                    showRealOccupantsDialog(room, occupants);
                }
                
                @Override
                public void onError(String error) {
                    loadingDialog.dismiss();
                    android.widget.Toast.makeText(itemView.getContext(),
                        "Eroare la încărcare: " + error, 
                        android.widget.Toast.LENGTH_LONG).show();
                }
            });
        }
        
        private void showRealOccupantsDialog(Room room, java.util.List<com.proiect.camin.model.dto.RoomOccupantDto> occupants) {
            StringBuilder message = new StringBuilder();
            message.append("Cameră: ").append(room.getDormName()).append(" - ").append(room.getName()).append("\n\n");
            
            if (occupants.isEmpty()) {
                message.append("Camera este liberă momentan.");
            } else {
                message.append("Ocupanți actuali:\n\n");
                for (int i = 0; i < occupants.size(); i++) {
                    com.proiect.camin.model.dto.RoomOccupantDto occupant = occupants.get(i);
                    message.append((i + 1)).append(". ").append(occupant.getDisplayInfo()).append("\n");
                    message.append("   Email: ").append(occupant.getStudentEmail()).append("\n");
                    if (occupant.getFundingType() != null) {
                        String fundingDisplay = occupant.getFundingType().equals("BUDGET") ? "Buget" : 
                                              occupant.getFundingType().equals("TAXA") ? "Taxă" : occupant.getFundingType();
                        message.append("   Finanțare: ").append(fundingDisplay).append("\n");
                    }
                    message.append("\n");
                }
                message.append("(Apasă pe un student pentru a vedea profilul)");
            }
            
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(itemView.getContext());
            builder.setTitle("Ocupanți Reali - " + room.getName());
            builder.setMessage(message.toString());
            builder.setPositiveButton("OK", null);
            
            // Add buttons for each occupant to view their profile
            if (!occupants.isEmpty()) {
                builder.setItems(occupants.stream()
                    .map(com.proiect.camin.model.dto.RoomOccupantDto::getStudentName)
                    .toArray(String[]::new), 
                    (dialog, which) -> {
                        com.proiect.camin.model.dto.RoomOccupantDto selectedOccupant = occupants.get(which);
                        navigateToStudentProfile(selectedOccupant);
                    });
            }
            
            builder.show();
        }
        
        private void navigateToStudentProfile(com.proiect.camin.model.dto.RoomOccupantDto occupant) {
            // For now, show a detailed info dialog
            // In a full implementation, this would navigate to a student profile activity
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(itemView.getContext());
            builder.setTitle("Profil Student - " + occupant.getStudentName());
            
            StringBuilder info = new StringBuilder();
            info.append("Nume: ").append(occupant.getStudentName()).append("\n");
            info.append("Email: ").append(occupant.getStudentEmail()).append("\n");
            if (occupant.getField() != null) {
                info.append("Specializare: ").append(occupant.getField()).append("\n");
            }
            if (occupant.getStudyLevel() != null && occupant.getYear() != null) {
                info.append("Nivel studiu: ").append(occupant.getStudyLevel()).append(occupant.getYear()).append("\n");
            }
            if (occupant.getFundingType() != null) {
                String fundingDisplay = occupant.getFundingType().equals("BUDGET") ? "Buget" : 
                                      occupant.getFundingType().equals("TAXA") ? "Taxă" : occupant.getFundingType();
                info.append("Finanțare: ").append(fundingDisplay).append("\n");
            }
            if (occupant.getAssignedFrom() != null) {
                info.append("Cazat din: ").append(occupant.getAssignedFrom()).append("\n");
            }
            if (occupant.getAssignedTo() != null) {
                info.append("Cazat până: ").append(occupant.getAssignedTo()).append("\n");
            } else {
                info.append("Status: Activ").append("\n");
            }
            
            builder.setMessage(info.toString());
            builder.setPositiveButton("OK", null);
            builder.setNeutralButton("Contact", (dialog, which) -> {
                // Open email app
                android.content.Intent emailIntent = new android.content.Intent(android.content.Intent.ACTION_SENDTO);
                emailIntent.setData(android.net.Uri.parse("mailto:" + occupant.getStudentEmail()));
                emailIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Campus Connect - Contact");
                try {
                    itemView.getContext().startActivity(emailIntent);
                } catch (Exception e) {
                    android.widget.Toast.makeText(itemView.getContext(),
                        "Nu s-a putut deschide aplicația de email", 
                        android.widget.Toast.LENGTH_SHORT).show();
                }
            });
            
            builder.show();
        }
    }
}
