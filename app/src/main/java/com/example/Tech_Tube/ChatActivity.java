package com.example.Tech_Tube;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Tech_Tube.model.ChatMessage;
import com.example.Tech_Tube.model.GroqChatRequest;
import com.example.Tech_Tube.model.GroqResponse;
import com.example.Tech_Tube.network.GroqRetrofitClient;
import com.example.Tech_Tube.network.GroqService;
import com.example.Tech_Tube.adapter.ChatAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView chatRecyclerView;
    private EditText chatInput;
    private ImageButton sendButton;

    private ChatAdapter chatAdapter;
    private List<ChatMessage> chatMessages = new ArrayList<>();

    // ✅ Conversation memory
    private List<GroqChatRequest.Message> conversation = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        chatInput = findViewById(R.id.chatInput);
        sendButton = findViewById(R.id.sendButton);

        chatAdapter = new ChatAdapter(chatMessages);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(chatAdapter);

        // ✅ System role (important for controlling AI behavior)
        conversation.add(new GroqChatRequest.Message(
                "system",
                "You are a helpful technology assistant inside the Tech Tube app. "
                        + "Answer clearly and concisely. Only discuss technology-related topics."
        ));

        sendButton.setOnClickListener(v -> {
            String message = chatInput.getText().toString().trim();
            if (!message.isEmpty()) {
                sendMessage(message);
                chatInput.setText("");
            }
        });
    }

    private void sendMessage(String message) {

        // ✅ Add user message to UI
        chatMessages.add(new ChatMessage(message, true));
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        chatRecyclerView.scrollToPosition(chatMessages.size() - 1);

        // ✅ Add to conversation memory
        conversation.add(new GroqChatRequest.Message("user", message));

        callGroq();
    }

    private void callGroq() {

        GroqService service = GroqRetrofitClient
                .getClient()
                .create(GroqService.class);

        GroqChatRequest request = new GroqChatRequest(conversation);

        Call<GroqResponse> call =
                service.classifyQuery("Bearer " + BuildConfig.GROQ_API_KEY, request);

        call.enqueue(new Callback<GroqResponse>() {
            @Override
            public void onResponse(Call<GroqResponse> call,
                                   Response<GroqResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    String reply = response.body()
                            .getChoices()
                            .get(0)
                            .getMessage()
                            .getContent();

                    // ✅ Add AI reply to UI
                    chatMessages.add(new ChatMessage(reply, false));
                    chatAdapter.notifyItemInserted(chatMessages.size() - 1);
                    chatRecyclerView.scrollToPosition(chatMessages.size() - 1);

                    // ✅ Add to conversation memory
                    conversation.add(
                            new GroqChatRequest.Message("assistant", reply)
                    );
                }
            }

            @Override
            public void onFailure(Call<GroqResponse> call, Throwable t) {

                chatMessages.add(new ChatMessage(
                        "Something went wrong. Please try again.",
                        false
                ));

                chatAdapter.notifyItemInserted(chatMessages.size() - 1);
                chatRecyclerView.scrollToPosition(chatMessages.size() - 1);
            }
        });
    }
}