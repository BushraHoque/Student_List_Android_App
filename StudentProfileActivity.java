package edu.ewubd.lab_project;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.NameValuePair;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;

public class StudentProfileActivity extends AppCompatActivity {
    private EditText etStudentId, etStudentName, etEmail, etContact;
    private ImageView ivPhoto;
    private Button btnCancel, btnSave;

    private KeyValueDB db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_profile);
        etStudentId = findViewById(R.id.etStudentId);
        etStudentName = findViewById(R.id.etStudentName);
        etEmail = findViewById(R.id.etEmail);
        etContact = findViewById(R.id.etContact);
        ivPhoto = findViewById(R.id.ivPhoto);
        btnCancel = findViewById(R.id.btnCancel);
        btnSave = findViewById(R.id.btnSave);
Intent i = this.getIntent();
if(i!=null){
    if(i.hasExtra("SID")){
        etStudentId.setText(i.getStringExtra("sid"));
        etStudentName.setText(i.getStringExtra("name"));
        etEmail.setText(i.getStringExtra("email"));
        etContact.setText(i.getStringExtra("contact"));
    }
}
        db=new KeyValueDB(this);

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfile();
            }
        });
    }
    private void saveProfile() {
        String studentId = etStudentId.getText().toString().trim();
        String studentName = etStudentName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String contact = etContact.getText().toString().trim();

        // VALIDATIONS
        if (studentId.length() < 13) {
            Toast.makeText(this, "Student ID should have 13 characters", Toast.LENGTH_LONG).show();
            return;
        }

        String tmp = studentId.replace("-", "");
        try {
            Long.parseLong(tmp);
        } catch (Exception e) {
            Toast.makeText(this, "ID should have only numbers and -", Toast.LENGTH_LONG).show();
            return;
        }

        if (studentName.length() < 2) {
            Toast.makeText(this, "Name should have minimum 2 characters", Toast.LENGTH_LONG).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Invalid email address", Toast.LENGTH_LONG).show();
            return;
        }

        if (!contact.matches("^\\+88\\d{11}$")) {
            Toast.makeText(this, "Contact must start with +88 and be 11 digits", Toast.LENGTH_LONG).show();
            return;
        }

        // SAVE TO DB
        String key = "std_" + studentId;
        String value = studentId + ";" + studentName + ";" + email + ";" + contact;

        boolean saved = false;

        if (db.insertKeyValue(key, value)) {
            saved = true;
        } else if (db.updateValueByKey(key, value)) {
            saved = true;
        }

        if (!saved) {
            Toast.makeText(this, "Something went wrong", Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Profile Saved Successfully", Toast.LENGTH_LONG).show();

        String keys[] = {"action","sid", "semester","key","value"};
        String values[] = {"backup","2022-1-60-154","2025-3",key,value};
        httpRequest(keys, values);

        // Close current page
        finish();
    }
    private void httpRequest(final String keys[],final String values[]){
        new AsyncTask<Void,Void,String>(){
            @Override
            protected String doInBackground(Void... voids) {
                List<NameValuePair> params=new ArrayList<NameValuePair>();
                for (int i=0; i<keys.length; i++){
                    params.add(new BasicNameValuePair(keys[i],values[i]));
                }
                String url= "https://www.muthosoft.com/univ/cse489/key_value.php";

                RemoteAccess ra =new RemoteAccess();
                try {
                    String data= ra.makeHttpRequest(url,"POST",params);
                return data;
            } catch (Exception e) {
                e.printStackTrace();
            }
                return null;
        }
        protected void onPostExecute(String data){
            if(data!=null){
                Toast.makeText(getApplicationContext(),data,Toast.LENGTH_SHORT).show();
            }
        }
    }.execute();
}

}