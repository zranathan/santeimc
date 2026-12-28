package com.example.santeimc;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.*;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

public class ProfilFragment extends Fragment {
    EditText etNom, etEmail, etTelephone, etMotDePasse;
    TextView tvMessageProfil;
    ImageView ivPhoto;
    String photoUri = "";

    ActivityResultLauncher<String[]> choisirPhoto = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    photoUri = uri.toString();
                    requireContext().getContentResolver().takePersistableUriPermission(
                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    ivPhoto.setPadding(0, 0, 0, 0);
                    ivPhoto.setImageURI(uri);
                }
            });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle b) {
        View v = inflater.inflate(R.layout.fragment_profil, container, false);
        etNom = v.findViewById(R.id.etNom);
        etEmail = v.findViewById(R.id.etEmail);
        etTelephone = v.findViewById(R.id.etTelephone);
        etMotDePasse = v.findViewById(R.id.etMotDePasse);
        tvMessageProfil = v.findViewById(R.id.tvMessageProfil);
        ivPhoto = v.findViewById(R.id.ivPhoto);
        chargerProfil();
        v.findViewById(R.id.btnChangerPhoto).setOnClickListener(x ->
                choisirPhoto.launch(new String[]{"image/*"}));
        v.findViewById(R.id.btnEnregistrer).setOnClickListener(x -> enregistrer());
        v.findViewById(R.id.btnRetour).setOnClickListener(x ->
                getParentFragmentManager().popBackStack());
        return v;
    }

    void chargerProfil() {
        SharedPreferences prefs = requireContext()
                .getSharedPreferences("profil", Context.MODE_PRIVATE);
        etNom.setText(prefs.getString("nom", ""));
        etEmail.setText(prefs.getString("email", ""));
        etTelephone.setText(prefs.getString("telephone", ""));
        photoUri = prefs.getString("photo", "");
        if (!photoUri.isEmpty()) {
            ivPhoto.setPadding(0, 0, 0, 0);
            ivPhoto.setImageURI(Uri.parse(photoUri));
        }
    }

    void enregistrer() {
        String nom = etNom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String telephone = etTelephone.getText().toString().trim();
        String motDePasse = etMotDePasse.getText().toString().trim();
        if (nom.isEmpty()) {
            tvMessageProfil.setTextColor(Color.parseColor("#B3261E"));
            tvMessageProfil.setText("Erreur : entre ton nom complet.");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tvMessageProfil.setTextColor(Color.parseColor("#B3261E"));
            tvMessageProfil.setText("Erreur : adresse e-mail invalide.");
            return;
        }
        if (!motDePasse.isEmpty() && motDePasse.length() < 6) {
            tvMessageProfil.setTextColor(Color.parseColor("#B3261E"));
            tvMessageProfil.setText("Erreur : mot de passe de 6 caractères minimum.");
            return;
        }
        SharedPreferences.Editor editor = requireContext()
                .getSharedPreferences("profil", Context.MODE_PRIVATE).edit();
        editor.putString("nom", nom);
        editor.putString("email", email);
        editor.putString("telephone", telephone);
        editor.putString("photo", photoUri);
        if (!motDePasse.isEmpty()) editor.putString("motDePasse", motDePasse);
        editor.apply();
        tvMessageProfil.setTextColor(Color.parseColor("#1E9E5A"));
        tvMessageProfil.setText("Profil enregistré ✓");
        Toast.makeText(requireContext(), "Profil enregistré", Toast.LENGTH_SHORT).show();
    }
}

