package com.proiect.camin.ui.feed;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.proiect.camin.databinding.ItemAttachmentBinding;
import com.proiect.camin.model.dto.TicketAttachmentDto;

import java.util.ArrayList;
import java.util.List;

public class AttachmentAdapter extends RecyclerView.Adapter<AttachmentAdapter.AttachmentViewHolder> {

    private List<TicketAttachmentDto> attachments = new ArrayList<>();
    private OnAttachmentClickListener clickListener;

    public interface OnAttachmentClickListener {
        void onAttachmentDownload(TicketAttachmentDto attachment);
    }

    public void setOnAttachmentClickListener(OnAttachmentClickListener listener) {
        this.clickListener = listener;
    }

    public void setAttachments(List<TicketAttachmentDto> attachments) {
        this.attachments = attachments != null ? attachments : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AttachmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAttachmentBinding binding = ItemAttachmentBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new AttachmentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AttachmentViewHolder holder, int position) {
        TicketAttachmentDto attachment = attachments.get(position);
        holder.bind(attachment);
    }

    @Override
    public int getItemCount() {
        return attachments.size();
    }

    class AttachmentViewHolder extends RecyclerView.ViewHolder {
        private final ItemAttachmentBinding binding;

        public AttachmentViewHolder(ItemAttachmentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.btnDownload.setOnClickListener(v -> {
                if (clickListener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    clickListener.onAttachmentDownload(attachments.get(getAdapterPosition()));
                }
            });
        }

        public void bind(TicketAttachmentDto attachment) {
            binding.tvFileName.setText(attachment.getFilename());
            binding.tvFileSize.setText(attachment.getFormattedSize());
            
            // Format upload date
            setUploadDate(attachment.getUploadedAt());
        }

        private void setUploadDate(String uploadedAt) {
            if (uploadedAt == null || uploadedAt.isEmpty()) {
                binding.tvUploadDate.setText("");
                return;
            }

            try {
                String dateOnly = uploadedAt.split("T")[0];
                // Show just day/month
                String[] parts = dateOnly.split("-");
                if (parts.length >= 3) {
                    binding.tvUploadDate.setText(parts[2] + " " + getMonthName(parts[1]));
                } else {
                    binding.tvUploadDate.setText(dateOnly);
                }
            } catch (Exception e) {
                binding.tvUploadDate.setText("");
            }
        }

        private String getMonthName(String month) {
            switch (month) {
                case "01": return "Ian";
                case "02": return "Feb";
                case "03": return "Mar";
                case "04": return "Apr";
                case "05": return "Mai";
                case "06": return "Iun";
                case "07": return "Iul";
                case "08": return "Aug";
                case "09": return "Sep";
                case "10": return "Oct";
                case "11": return "Noi";
                case "12": return "Dec";
                default: return month;
            }
        }
    }
}
