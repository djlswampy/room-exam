package com.example.roomexam;

import static com.example.roomexam.AppDatabase.MIGRATION_1_2;

import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import com.example.roomexam.databinding.ActivityMainBinding;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private String fName = "";
    private String lName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        AppDatabase db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "Nova_Database").addMigrations(MIGRATION_1_2).build(); // AppDatabase 초기화

        // DAO 객체 초기화
        // Room은 내부적으로 인터페이스를 구현한 객체를 생성하여 반환하는 방식으로 인터페이스를 "객체처럼" 사용할 수 있게 해줌
        UserDao userDao = db.userDao();


        binding.etFirst.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void afterTextChanged(Editable editable) {
                fName = binding.etFirst.getText().toString();
            }
        });

        binding.etLast.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void afterTextChanged(Editable editable) {
                lName = binding.etLast.getText().toString();
            }
        });

        binding.btnAdd.setOnClickListener(v -> {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    // user 저장
                    User user = new User();
                    user.firstName = fName;
                    user.lastName = lName;
                    userDao.insertAll(user); // DAO : insert

                    // 저장된 유저 리스트
                    List<User> users = userDao.getAll(); // DAO : select

                    // 유저 명단 textview
                    StringBuilder userInfo = new StringBuilder();
                    for (User usr : users) {
                        userInfo.append("ID: ").append(usr.uid)
                                .append(", Name: ").append(usr.firstName)
                                .append(" ").append(usr.lastName).append("\n");
                    }

                    // UI 업데이트는 메인 스레드에서 수행
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            // 리셋
                            fName = "";
                            lName = "";
                            binding.etFirst.setText("");
                            binding.etLast.setText("");

                            binding.tvUsers.setText(userInfo.toString());
                        }
                    });
                }
            }).start();
        });
    }
    
}