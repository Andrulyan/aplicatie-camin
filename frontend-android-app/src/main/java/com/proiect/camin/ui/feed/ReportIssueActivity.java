package com.proiect.camin.ui.feed;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityReportIssueBinding;
import com.proiect.camin.model.dto.CreateTicketReq;
import com.proiect.camin.model.dto.TicketDto;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportIssueActivity extends AppCompatActivity {
    private static final String TAG = "ReportIssueActivity";
    private ActivityReportIssueBinding binding;
    private FeedApi feedApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReportIssueBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        feedApi = RetrofitProvider.getFeedApi(this);
        
        setupToolbar();
        setupCategorySpinner();
        setupButtons();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Raporteaza problema");
        }
    }

    private void setupCategorySpinner() {
        String[] categories = {
            "Selecteaza categoria...",
            "Probleme tehnice",
            "Curatenie",
            "Mentenanta",
            "Securitate",
            "Zgomot",
            "Alte probleme"
        };
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCategory.setAdapter(adapter);
    }

    private void setupButtons() {
        binding.btnSubmit.setOnClickListener(v -> submitTicket());
        binding.btnViewMyTickets.setOnClickListener(v -> {
            Intent intent = new Intent(this, MyTicketsActivity.class);
            startActivity(intent);
        });
    }

    private void submitTicket() {
        String category = getSelectedCategory();
        String title = binding.etTitle.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();

        // Validation
        if (category == null) {
            Toast.makeText(this, "Selecteaza o categorie", Toast.LENGTH_SHORT).show();
            return;
        }

        if (title.isEmpty()) {
            binding.etTitle.setError("Titlul este obligatoriu");
            return;
        }

        if (description.isEmpty()) {
            binding.etDescription.setError("Descrierea este obligatorie");
            return;
        }

        // Create ticket request
        CreateTicketReq request = new CreateTicketReq(category, title, description, null, null);

        binding.btnSubmit.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        Call<TicketDto> call = feedApi.createTicket(request);
        call.enqueue(new Callback<TicketDto>() {
            @Override
            public void onResponse(Call<TicketDto> call, Response<TicketDto> response) {
                binding.btnSubmit.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ReportIssueActivity.this, "Tichet creat cu succes! ID: " + response.body().getId(), Toast.LENGTH_LONG).show();
                    clearForm();
                } else {
                    Log.e(TAG, "Failed to create ticket: " + response.code());
                    Toast.makeText(ReportIssueActivity.this, "Eroare la crearea tichetului", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TicketDto> call, Throwable t) {
                binding.btnSubmit.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);
                Log.e(TAG, "Network error creating ticket", t);
                Toast.makeText(ReportIssueActivity.this, "Eroare de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getSelectedCategory() {
        int position = binding.spinnerCategory.getSelectedItemPosition();
        if (position == 0) return null; // "Selecteaza categoria..."
        
        // Map display names to backend enum values
        String[] categories = {"", "MAINTENANCE", "CLEANING", "MAINTENANCE", "SECURITY", "NOISE", "OTHER"};
        return categories[position];
    }

    private void clearForm() {
        binding.spinnerCategory.setSelection(0);
        binding.etTitle.setText("");
        binding.etDescription.setText("");
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
