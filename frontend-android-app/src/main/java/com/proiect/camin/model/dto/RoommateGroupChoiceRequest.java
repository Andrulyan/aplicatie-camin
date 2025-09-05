package com.proiect.camin.model.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RoommateGroupChoiceRequest {
    @SerializedName("peerIds")
    private List<Long> peerIds;

    public RoommateGroupChoiceRequest(List<Long> peerIds) {
        this.peerIds = peerIds;
    }

    public List<Long> getPeerIds() {
        return peerIds;
    }

    public void setPeerIds(List<Long> peerIds) {
        this.peerIds = peerIds;
    }
}
