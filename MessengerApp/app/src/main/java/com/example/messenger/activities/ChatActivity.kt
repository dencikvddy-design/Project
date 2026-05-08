package com.example.messenger.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.messenger.adapter.MessageAdapter
import com.example.messenger.databinding.ActivityChatBinding
import com.example.messenger.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.Date
import java.util.UUID

class ChatActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChatBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference
    private lateinit var adapter: MessageAdapter
    private var currentUserId: String? = null
    private var currentUserName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        currentUserId = auth.currentUser?.uid
        if (currentUserId == null) {
            finish()
            return
        }

        // получаем имя пользователя
        FirebaseDatabase.getInstance().getReference("users")
            .child(currentUserId!!).child("name")
            .get().addOnSuccessListener {
                currentUserName = it.value.toString()
            }

        dbRef = FirebaseDatabase.getInstance().getReference("messages")

        adapter = MessageAdapter(currentUserId!!)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        // слушаем сообщения в реальном времени
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Message>()
                for (child in snapshot.children) {
                    val msg = child.getValue(Message::class.java)
                    if (msg != null) list.add(msg)
                }
                list.sortBy { it.timestamp }
                adapter.submitList(list)
                binding.recyclerView.scrollToPosition(list.size - 1)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ChatActivity, "Ошибка загрузки", Toast.LENGTH_SHORT).show()
            }
        })

        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text.toString().trim()
            if (text.isNotEmpty() && currentUserName != null) {
                val message = Message(
                    id = UUID.randomUUID().toString(),
                    text = text,
                    senderId = currentUserId!!,
                    senderName = currentUserName!!,
                    timestamp = Date()
                )
                dbRef.child(message.id).setValue(message)
                binding.etMessage.text.clear()
            }
        }
    }
}