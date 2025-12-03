package edu.ewubd.lab_project;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.NameValuePair;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private EditText etCourseCode, etDate;
    private Button btnExit, btnAddStudent;
    private ListView lvStudents;
    private ArrayList<Attendance>attendances;
    private CustomAdapter customAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        etCourseCode = findViewById(R.id.etCourseCode);
        etDate = findViewById(R.id.etDate);
        btnExit = findViewById(R.id.btnExit);
        btnAddStudent = findViewById(R.id.btnAddStudent);

        lvStudents=findViewById(R.id.lvStudents);
        attendances=new ArrayList<>();
        customAdapter=new CustomAdapter(this, attendances);

        lvStudents.setAdapter(customAdapter);//saving in the list



        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnAddStudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MainActivity.this, StudentProfileActivity.class);
                startActivity(i);
            }
        });
        lvStudents.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                String studentId = attendances.get(position).sid;
                String key = "std_"+studentId;
                String q = "SELECT * FROM key_value_pairs WHERE keyname= '"+key+"'";
                KeyValueDB db= new KeyValueDB(MainActivity.this);

                Cursor c = db.execute(q);
                if(c!= null){
                    c.moveToNext();
                    String value = c.getString(1);
                    String[] info = value.split(";");
                    Intent i = new Intent (MainActivity.this, StudentProfileActivity.class);
                    i.putExtra("sid", studentId);
                    i.putExtra("name", info[1]);
                    i.putExtra("email", info[2]);
                    i.putExtra("contact", info[3]);
                    startActivity(i);

                }
            }
        });
    }


    //LOADING DATA
    @Override
    protected void onResume() {
        super.onResume();
        loadStudentListFromLocalDB();
    }


    private void loadStudentListFromLocalDB() {
        attendances.clear();

        String q ="SELECT * FROM key_value_pairs WHERE keyname LIKE 'std_%'";
        KeyValueDB db = new KeyValueDB(this);
        Cursor c = db.execute(q);

        if (c != null) {
            while (c.moveToNext()) {
                String key = c.getString(0);
                String value = c.getString(1);



                String[] stdInfo = value.split(";");

                String sid = stdInfo[0];
                String name = stdInfo[1];
                Attendance att=new Attendance(sid, name, false);
                attendances.add(att);

            }
            c.close();
        }

        db.close();

        customAdapter.notifyDataSetChanged();
        loadDataFromRemoteDB();
    }
    private void loadDataFromRemoteDB(){
        String keys[] = {"action", "sid", "semester"};
        String values[] = {"restore","2022-1-60-154","2025-3"};
        httpRequest(keys, values);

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
                    //Toast.makeText(getApplicationContext(),data,Toast.LENGTH_SHORT).show();
                    System.out.println("Following is the data (JSONString) that you have  stored in remote db");
                    System.out.println(data);
                }
            }
        }.execute();
    }



}
