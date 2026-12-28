package com.example.santeimc;

import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.util.Locale;

public class ResultatFragment extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle b) {
        View v = inflater.inflate(R.layout.fragment_resultat, container, false);
        TextView tvImc = v.findViewById(R.id.tvImc);
        TextView tvInfos = v.findViewById(R.id.tvInfos);
        TextView tvAlerte = v.findViewById(R.id.tvAlerte);
        TextView tvCategorie = v.findViewById(R.id.tvCategorie);
        TextView tvExplication = v.findViewById(R.id.tvExplication);
        TextView tvPoidsReference = v.findViewById(R.id.tvPoidsReference);
        TextView tvAlimentation = v.findViewById(R.id.tvAlimentation);
        TextView tvActivite = v.findViewById(R.id.tvActivite);

        double imc = 0, poids = 0, taille = 0;
        int age = 0;
        String sexe = "";
        if (getArguments() != null) {
            imc = getArguments().getDouble("IMC");
            poids = getArguments().getDouble("POIDS");
            taille = getArguments().getDouble("TAILLE");
            age = getArguments().getInt("AGE");
            sexe = getArguments().getString("SEXE", "");
        }
        tvImc.setText(String.format(Locale.FRANCE, "IMC : %.1f", imc));
        tvInfos.setText(String.format(Locale.FRANCE, "%.0f kg · %.2f m · %d ans · %s", poids, taille, age, sexe));
        tvPoidsReference.setText(String.format(Locale.FRANCE,
                "Poids de référence pour ta taille : entre %.1f kg et %.1f kg.",
                18.5 * taille * taille, 24.9 * taille * taille));

        if (imc < 18.5) {
            tvImc.setTextColor(Color.parseColor("#2E7CD6"));
            tvAlerte.setText("⚠ Il est conseillé de consulter un médecin.");
            tvCategorie.setText("CATÉGORIE : IMC INFÉRIEUR À LA RÉFÉRENCE ADULTE\nSeuil : inférieur à 18,5 kg/m²");
            tvExplication.setText("Ton IMC est en dessous de la référence adulte. Cela peut être lié à une alimentation insuffisante ou à un autre problème de santé.");
            tvAlimentation.setText("• Ajoute une collation : arachides, yaourt ou fruit\n• Riz et haricots, œufs, poisson\n• Mange 3 repas réguliers, sans sauter de repas");
            tvActivite.setText("• Renforcement 2 fois par semaine\n• Squats et pompes au mur\n• Marche régulière, sans excès");
        } else if (imc < 25) {
            tvImc.setTextColor(Color.parseColor("#1E9E5A"));
            tvAlerte.setText("✓ Ton IMC est dans la référence adulte.");
            tvCategorie.setText("CATÉGORIE : IMC NORMAL\nSeuil : entre 18,5 et 24,9 kg/m²");
            tvExplication.setText("Ton poids est adapté à ta taille. Continue tes bonnes habitudes.");
            tvAlimentation.setText("• Repas équilibrés : légumes, protéines, féculents\n• Bois de l'eau régulièrement\n• Limite les boissons sucrées");
            tvActivite.setText("• Marche 30 minutes par jour\n• Sport 2 à 3 fois par semaine");
        } else if (imc < 30) {
            tvImc.setTextColor(Color.parseColor("#E67E22"));
            tvAlerte.setText("⚠ Surveille ton alimentation et ton activité.");
            tvCategorie.setText("CATÉGORIE : SURPOIDS\nSeuil : entre 25 et 29,9 kg/m²");
            tvExplication.setText("Ton IMC est au-dessus de la référence adulte. De petits changements réguliers peuvent aider.");
            tvAlimentation.setText("• Réduis les fritures et les boissons sucrées\n• Plus de légumes, moins de grosses portions\n• Évite de grignoter entre les repas");
            tvActivite.setText("• Marche rapide 30 minutes par jour\n• Monte les escaliers quand c'est possible");
        } else {
            tvImc.setTextColor(Color.parseColor("#D64545"));
            tvAlerte.setText("⚠ Il est conseillé de consulter un médecin.");
            tvCategorie.setText("CATÉGORIE : OBÉSITÉ\nSeuil : 30 kg/m² et plus");
            tvExplication.setText("Ton IMC est nettement au-dessus de la référence adulte. Un avis médical est recommandé.");
            tvAlimentation.setText("• Réduis sucre, fritures et boissons sucrées\n• Privilégie légumes, poisson, haricots\n• Ne fais pas de régime brutal sans avis médical");
            tvActivite.setText("• Commence par la marche douce chaque jour\n• Augmente progressivement, sans forcer");
        }

        v.findViewById(R.id.btnNouveauCalcul).setOnClickListener(x ->
                getParentFragmentManager().popBackStack());
        return v;
    }
}
