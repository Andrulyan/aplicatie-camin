package com.proiect.camin.ui.admin;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityCreateEventBinding;
import com.proiect.camin.model.dto.EventDto;
import com.proiect.camin.model.dto.EventCreateDto;
import com.proiect.camin.services.EventService;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class CreateEventActivity extends AppCompatActivity {
    private static final String TAG = "CreateEventActivity";
    
    private ActivityCreateEventBinding binding;
    private EventService eventService;
    private Date startDateTime;
    private Date endDateTime;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateEventBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        eventService = new EventService(this);
        
        setupToolbar();
        setupViews();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Creaza Eveniment");
        }
    }
    
    private void setupViews() {
        binding.btnSelectStartDate.setOnClickListener(v -> selectStartDateTime());
        binding.btnSelectEndDate.setOnClickListener(v -> selectEndDateTime());
        binding.btnCreateEvent.setOnClickListener(v -> createEvent());
        
        // Auto-precompletare la următoarea oră întreagă + 1h durată
        presetDefaultTimes();
    }
    
    private void selectStartDateTime() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog dateDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                TimePickerDialog timeDialog = new TimePickerDialog(
                    this,
                    (timeView, hourOfDay, minute) -> {
                        Calendar cal = Calendar.getInstance();
                cal.set(year, month, dayOfMonth, hourOfDay, minute);
                startDateTime = cal.getTime();
                        updateStartDateButton();
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                );
                timeDialog.show();
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        dateDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dateDialog.show();
    }
    
    private void selectEndDateTime() {
        if (startDateTime == null) {
            Toast.makeText(this, "Selecteaza mai intai data de inceput", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(startDateTime);
        
        DatePickerDialog dateDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                TimePickerDialog timeDialog = new TimePickerDialog(
                    this,
                    (timeView, hourOfDay, minute) -> {
                        Calendar cal = Calendar.getInstance();
                cal.set(year, month, dayOfMonth, hourOfDay, minute);
                Date selectedEnd = cal.getTime();
                        if (selectedEnd.after(startDateTime)) {
                            endDateTime = selectedEnd;
                            updateEndDateButton();
                        } else {
                            Toast.makeText(this, "Data de sfarsit trebuie sa fie dupa data de inceput", Toast.LENGTH_SHORT).show();
                        }
                    },
                    startCal.get(Calendar.HOUR_OF_DAY) + 1,
                    startCal.get(Calendar.MINUTE),
                    true
                );
                timeDialog.show();
            },
            startCal.get(Calendar.YEAR),
            startCal.get(Calendar.MONTH),
            startCal.get(Calendar.DAY_OF_MONTH)
        );
        
        dateDialog.getDatePicker().setMinDate(startCal.getTimeInMillis());
        dateDialog.show();
    }
    
    private void updateStartDateButton() {
        if (startDateTime != null) {
            SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            String dateStr = formatter.format(startDateTime);
            binding.btnSelectStartDate.setText("Start: " + dateStr);
        }
    }
    
    private void updateEndDateButton() {
        if (endDateTime != null) {
            SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            String dateStr = formatter.format(endDateTime);
            binding.btnSelectEndDate.setText("Sfarsit: " + dateStr);
        }
    }
    
    private void presetDefaultTimes() {
        Calendar now = Calendar.getInstance();
        
        // Setează la următoarea oră întreagă
        now.add(Calendar.HOUR_OF_DAY, 1);
        now.set(Calendar.MINUTE, 0);
        now.set(Calendar.SECOND, 0);
        now.set(Calendar.MILLISECOND, 0);
        
        startDateTime = now.getTime();
        updateStartDateButton();
        
        // End time = start time + 1 oră
        now.add(Calendar.HOUR_OF_DAY, 1);
        endDateTime = now.getTime();
        updateEndDateButton();
        
        // Update button texts to show presets
        binding.btnSelectStartDate.setText("Start: " + 
            new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(startDateTime));
        binding.btnSelectEndDate.setText("Sfarsit: " + 
            new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(endDateTime));
    }
    
    private void createEvent() {
        String title = binding.etTitle.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();
        String location = binding.etLocation.getText().toString().trim();
        String tagsStr = binding.etTags.getText().toString().trim();
        String capacityStr = binding.etCapacity.getText().toString().trim();
        
        // Validation
        if (title.isEmpty()) {
            binding.etTitle.setError("Titlul este obligatoriu");
            return;
        }
        
        if (description.isEmpty()) {
            binding.etDescription.setError("Descrierea este obligatorie");
            return;
        }
        
        if (startDateTime == null) {
            Toast.makeText(this, "Selecteaza data de inceput", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (endDateTime == null) {
            Toast.makeText(this, "Selecteaza data de sfarsit", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Integer capacity = null;
        if (!capacityStr.isEmpty()) {
            try {
                capacity = Integer.parseInt(capacityStr);
                if (capacity <= 0) {
                    binding.etCapacity.setError("Capacitatea trebuie sa fie pozitiva");
                    return;
                }
            } catch (NumberFormatException e) {
                binding.etCapacity.setError("Capacitatea trebuie sa fie un numar");
                return;
            }
        }
        
        showLoading(true);
        
        // Convert Date to ISO string format expected by backend
        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        
        // Convert tags string to list
        List<String> tagsList = null;
        if (!tagsStr.isEmpty()) {
            tagsList = Arrays.asList(tagsStr.split(","));
            // Trim whitespace from each tag
            tagsList = tagsList.stream().map(String::trim).collect(Collectors.toList());
        }
        
        EventCreateDto eventCreate = new EventCreateDto();
        eventCreate.setTitle(title);
        eventCreate.setDescription(description);
        eventCreate.setLocation(location.isEmpty() ? null : location);
        eventCreate.setStartAt(isoFormat.format(startDateTime));
        eventCreate.setEndAt(isoFormat.format(endDateTime));
        eventCreate.setCapacity(capacity);
        eventCreate.setTags(tagsList);
        
        eventService.createEvent(eventCreate, new EventService.EventCallback<EventDto>() {
            @Override
            public void onSuccess(EventDto result) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(CreateEventActivity.this, "Eveniment creat cu succes!", Toast.LENGTH_LONG).show();
                    finish();
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    showError("Eroare la crearea evenimentului: " + error);
                });
            }
        });
    }
    
    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnCreateEvent.setEnabled(!show);
        binding.btnSelectStartDate.setEnabled(!show);
        binding.btnSelectEndDate.setEnabled(!show);
        
        binding.etTitle.setEnabled(!show);
        binding.etDescription.setEnabled(!show);
        binding.etLocation.setEnabled(!show);
        binding.etTags.setEnabled(!show);
        binding.etCapacity.setEnabled(!show);
    }
    
    private void showError(String error) {
        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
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
