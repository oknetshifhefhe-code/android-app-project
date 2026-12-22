// Student Number: 12433225
// Purpose: Home Loan Eligibility and Calculation Application for ICT2612 Assignment 3

package com.example.s12433225;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private TextView txtTitle;
    private EditText edtSurname, edtLoanAmount, edtYears, edtAddress, edtCell, edtIncome, edtTotal, edtMonthlyPayment;
    private RadioGroup rgGender;
    private Button btnCalculate, btnUpdate, btnExit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Link Java variables to XML Layout elements
        txtTitle = findViewById(R.id.txtTitle);
        edtSurname = findViewById(R.id.edtSurname);
        edtLoanAmount = findViewById(R.id.edtLoanAmount);
        edtYears = findViewById(R.id.edtYears);
        edtAddress = findViewById(R.id.edtAddress);
        edtCell = findViewById(R.id.edtCell);
        edtIncome = findViewById(R.id.edtIncome);
        edtTotal = findViewById(R.id.edtTotal);
        edtMonthlyPayment = findViewById(R.id.edtMonthlyPayment);
        rgGender = findViewById(R.id.rgGender);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnExit = findViewById(R.id.btnExit);

        // Display Student ID in title as required
        if (txtTitle != null) {
            txtTitle.setText("Applicant ID: 12433225");
        }

        // Calculate button functionality
        btnCalculate.setOnClickListener(v -> calculateLoan());

        // Update button navigates to UpdateActivity screen
        btnUpdate.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UpdateActivity.class);
            startActivity(intent);
        });

        // Exit button closes the app
        btnExit.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Load saved text file data whenever returning to this screen
        loadSavedData();
    }

    private void calculateLoan() {
        try {
            String incomeStr = edtIncome.getText().toString().trim();
            String loanStr = edtLoanAmount.getText().toString().trim();
            String yearsStr = edtYears.getText().toString().trim();

            if (incomeStr.isEmpty() || loanStr.isEmpty() || yearsStr.isEmpty()) {
                Toast.makeText(this, "Please enter income, loan amount, and years.", Toast.LENGTH_SHORT).show();
                return;
            }

            double income = Double.parseDouble(incomeStr);
            double loanAmount = Double.parseDouble(loanStr);
            int years = Integer.parseInt(yearsStr);

            if (years <= 0) {
                Toast.makeText(this, "Years must be greater than 0.", Toast.LENGTH_SHORT).show();
                return;
            }

            double maxLoan = 0;
            double interestRate = 0;

            // Income bracket evaluation using required criteria
            if (income >= 5000 && income <= 15000) {
                maxLoan = 100000;
                interestRate = 0.115; // 11.5%
            } else if (income > 15000 && income <= 45000) {
                maxLoan = 1000000;
                interestRate = 0.125; // 12.5%
            } else if (income > 45000) {
                maxLoan = 5000000;
                interestRate = 0.15;  // 15%
            } else {
                Toast.makeText(this, "Monthly income below the minimum eligible threshold (R5 000).", Toast.LENGTH_LONG).show();
                return;
            }

            // Verify requested loan amount against maximum allowable amount
            if (loanAmount > maxLoan) {
                Toast.makeText(this, "Application Unsuccessful: Loan amount exceeds maximum permitted (R" + maxLoan + ").", Toast.LENGTH_LONG).show();
                return;
            }

            // Calculations based on assignment formulas
            // Total = LoanAmt * IntRate * years
            double total = loanAmount * interestRate * years;

            // PremiumPerMonth = (Total/years)/12
            double monthlyPayment = (total / years) / 12;

            // Display results formatted in ZAR (Rand)
            edtTotal.setText(String.format("R %.2f", total));
            edtMonthlyPayment.setText(String.format("R %.2f", monthlyPayment));

            Toast.makeText(this, "Loan Application Successful!", Toast.LENGTH_LONG).show();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numeric values.", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadSavedData() {
        File file = new File(getFilesDir(), "applicant_info.txt");
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String surname = br.readLine();
                String address = br.readLine();
                String cell = br.readLine();
                String income = br.readLine();

                if (surname != null) edtSurname.setText(surname);
                if (address != null) edtAddress.setText(address);
                if (cell != null) edtCell.setText(cell);
                if (income != null) edtIncome.setText(income);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}