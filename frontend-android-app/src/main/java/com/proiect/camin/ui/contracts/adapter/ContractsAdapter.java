package com.proiect.camin.ui.contracts.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.proiect.camin.databinding.ItemContractBinding;
import com.proiect.camin.model.dto.ContractDto;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ContractsAdapter extends ListAdapter<ContractDto, ContractsAdapter.ContractViewHolder> {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(new Locale("ro", "RO"));
    
    public ContractsAdapter() {
        super(DIFF_CALLBACK);
    }
    
    private static final DiffUtil.ItemCallback<ContractDto> DIFF_CALLBACK = new DiffUtil.ItemCallback<ContractDto>() {
        @Override
        public boolean areItemsTheSame(@NonNull ContractDto oldItem, @NonNull ContractDto newItem) {
            return oldItem.getId().equals(newItem.getId());
        }
        
        @Override
        public boolean areContentsTheSame(@NonNull ContractDto oldItem, @NonNull ContractDto newItem) {
            return oldItem.equals(newItem);
        }
    };
    
    @NonNull
    @Override
    public ContractViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemContractBinding binding = ItemContractBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ContractViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ContractViewHolder holder, int position) {
        holder.bind(getItem(position));
    }
    
    static class ContractViewHolder extends RecyclerView.ViewHolder {
        private final ItemContractBinding binding;
        
        public ContractViewHolder(@NonNull ItemContractBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(ContractDto contract) {
            binding.textContractId.setText("Contract #" + contract.getId());
            binding.textRoomInfo.setText(contract.getDormName() + " - Camera " + contract.getRoomNumber());
            binding.textPeriod.setText(String.format("%s - %s", 
                    contract.getStartDate().format(DATE_FORMATTER),
                    contract.getEndDate() != null ? contract.getEndDate().format(DATE_FORMATTER) : "Prezent"));
            
            binding.textTotalDue.setText(CURRENCY_FORMAT.format(contract.getTotalDue()));
            
            if (contract.getReduction() != null && contract.getReduction().compareTo(java.math.BigDecimal.ZERO) > 0) {
                binding.textReduction.setText("Reducere: " + CURRENCY_FORMAT.format(contract.getReduction()));
                binding.textReduction.setVisibility(android.view.View.VISIBLE);
            } else {
                binding.textReduction.setVisibility(android.view.View.GONE);
            }
            
            // Set status color and text
            String statusText = getStatusText(contract.getStatus());
            binding.textStatus.setText(statusText);
            
            int statusColor = getStatusColor(contract.getStatus());
            binding.textStatus.setTextColor(statusColor);
        }
        
        private String getStatusText(String status) {
            switch (status) {
                case "ACTIVE": return "Activ";
                case "CLOSED": return "Închis";
                default: return status;
            }
        }
        
        private int getStatusColor(String status) {
            switch (status) {
                case "ACTIVE": return 0xFF4CAF50; // Green
                case "CLOSED": return 0xFF757575; // Gray
                default: return 0xFF2196F3; // Blue
            }
        }
    }
}
