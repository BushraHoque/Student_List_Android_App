package edu.ewubd.lab_project;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.AsyncTask;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.NameValuePair;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;


public class CustomAdapter extends ArrayAdapter {
    Context context;
    ArrayList<Attendance> arrayList;
    LayoutInflater inflater;
    //constructor
    public CustomAdapter(Context context, ArrayList<Attendance> arrayList){
        super(context, R.layout.row_attendance, arrayList);
        this.context = context;
        this.arrayList = arrayList;
        this.inflater = LayoutInflater.from(context);
    }
//layout inflater,getview(),row view have template refernce

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View rowView = inflater.inflate(R.layout.row_attendance, parent, false);

        TextView tvSid = rowView.findViewById(R.id.tvStudentId);
        TextView tvName = rowView.findViewById(R.id.tvStudentName);
        RadioButton rbPresent = rowView.findViewById(R.id.radioPresent);
        RadioButton rbAbsent = rowView.findViewById(R.id.radioAbsent);

        Attendance att = this.arrayList.get(position);

        tvSid.setText(att.sid);
        tvName.setText(att.name);
        rbPresent.setChecked(att.isPresent);

        tvSid.setClickable(true);
        tvSid.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String key = "std_" + att.sid;
                String q = "SELECT * FROM key_value_pairs WHERE keyname= '" + key + "'";
                KeyValueDB db = new KeyValueDB(context);

                Cursor c = db.execute(q);
                if (c != null) {
                    c.moveToNext();
                    String value = c.getString(1);
                    String[] info = value.split(";");
                    Intent i = new Intent(context, StudentProfileActivity.class);
                    i.putExtra("sid", att.sid);
                    i.putExtra("name", info[1]);
                    i.putExtra("email", info[2]);
                    i.putExtra("contact", info[3]);
                    context.startActivity(i);

                }
            }



        });

        tvSid.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                String key = "std_"+att.sid;
                showConsentDialogBox(att.sid, att.name);//popup box

                return true;
            }
        });

        return rowView;
    }
    private void showConsentDialogBox(String sid, String name){
        String key = "std_"+sid;
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Warning");
        builder.setMessage("Do you really want to remove "+name+" from the student list?");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            removeStudent(key);
        });
        builder.setNegativeButton("No", (dialog, which) -> {
            dialog.dismiss();
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }
    private void removeStudent(String key){
        // remote data from local db
        KeyValueDB db = new KeyValueDB(context);
        db.deleteDataByKey(key);
        db.close();
        // Store student profile to remote database
        String keys[] = {"action", "sid", "semester", "key"};
        String values[] = {"remove", "2020-1-60-123", "2025-3", key};
        httpRequest(keys, values);
    }

    private void httpRequest(final String keys[],final String values[]){
        new AsyncTask<Void,Void,String>(){
            @Override
            protected String doInBackground(Void... voids) {
                List<NameValuePair> params = new ArrayList<NameValuePair>();
                for (int i=0; i<keys.length; i++){
                    params.add(new BasicNameValuePair(keys[i],values[i]));
                }
                String url= "https://www.muthosoft.com/univ/cse489/key_value.php";
                try {
                    RemoteAccess ra = new RemoteAccess();
                    String data = ra.makeHttpRequest(url, "POST", params);
                    return data;
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
            protected void onPostExecute(String data){
                if(data!=null){
                    Toast.makeText(context, data, Toast.LENGTH_SHORT).show();
                }
            }
        }.execute();
    }


}
