package com.example.santeimc;

import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.fragment.app.Fragment;

import java.util.*;

public class FormulaireFragment extends Fragment {
    EditText etPoids, etTaille;
    TextView tvErreur;
    Spinner spJour, spMois, spAnnee;
    RadioGroup rgSexe;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle b) {
        View v = inflater.inflate(R.layout.fragment_formulaire_imc, container, false);
        etPoids = v.findViewById(R.id.etPoids);
        etTaille = v.findViewById(R.id.etTaille);
        tvErreur = v.findViewById(R.id.tvErreur);
        spJour = v.findViewById(R.id.spJour);
        spMois = v.findViewById(R.id.spMois);
        spAnnee = v.findViewById(R.id.spAnnee);
        rgSexe = v.findViewById(R.id.rgSexe);

        remplir(spJour, "Jour", 1, 31);
        remplir(spMois, "Mois", 1, 12);
        List<String> annees = new ArrayList<>();
        annees.add("Année");
        int anneeActuelle = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = anneeActuelle; i >= anneeActuelle - 100; i--) annees.add(String.valueOf(i));
        spAnnee.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, annees));

        v.findViewById(R.id.btnPoidsMoins).setOnClickListener(x -> changer(etPoids, -1));
        v.findViewById(R.id.btnPoidsPlus).setOnClickListener(x -> changer(etPoids, 1));
        v.findViewById(R.id.btnTailleMoins).setOnClickListener(x -> changer(etTaille, -0.01));
        v.findViewById(R.id.btnTaillePlus).setOnClickListener(x -> changer(etTaille, 0.01));
        v.findViewById(R.id.btnCalculer).setOnClickListener(x -> calculer());
        v.findViewById(R.id.btnProfil).setOnClickListener(x ->
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new ProfilFragment())
                        .addToBackStack(null).commit());
        return v;
    }

    void remplir(Spinner sp, String titre, int debut, int fin) {
        List<String> liste = new ArrayList<>();
        liste.add(titre);
        for (int i = debut; i <= fin; i++) liste.add(String.valueOf(i));
        sp.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, liste));
    }

    double lire(EditText et) {
        try {
            return Double.parseDouble(et.getText().toString().trim().replace(',', '.'));
        } catch (Exception e) {
            return 0;
        }
    }

    void changer(EditText et, double pas) {
        double valeur = lire(et);
        if (valeur == 0) valeur = (et == etPoids) ? 70 : 1.75;
        valeur = Math.max(0, valeur + pas);
        et.setText(String.format(Locale.FRANCE, et == etPoids ? "%.0f" : "%.2f", valeur));
    }

    void calculer() {
        double poids = lire(etPoids);
        double taille = lire(etTaille);
        if (taille > 3) taille = taille / 100.0;
        if (poids < 20 || poids > 300) {
            tvErreur.setText("Erreur : entre un poids entre 20 et 300 kg.");
            return;
        }
        if (taille < 1.0 || taille > 2.5) {
            tvErreur.setText("Erreur : entre une taille comme 1,75.");
            return;
        }
        if (spJour.getSelectedItemPosition() == 0 || spMois.getSelectedItemPosition() == 0
                || spAnnee.getSelectedItemPosition() == 0) {
            tvErreur.setText("Erreur : choisis ta date de naissance complète.");
            return;
        }
        int jour = Integer.parseInt(spJour.getSelectedItem().toString());
        int mois = Integer.parseInt(spMois.getSelectedItem().toString());
        int annee = Integer.parseInt(spAnnee.getSelectedItem().toString());
        Calendar naissance = Calendar.getInstance();
        naissance.set(annee, mois - 1, jour);
        Calendar aujourdhui = Calendar.getInstance();
        int age = aujourdhui.get(Calendar.YEAR) - annee;
        if (aujourdhui.get(Calendar.DAY_OF_YEAR) < naissance.get(Calendar.DAY_OF_YEAR)) age--;

        String sexe = "Non renseigné";
        int id = rgSexe.getCheckedRadioButtonId();
        if (id == R.id.rbFeminin) sexe = "Féminin";
        if (id == R.id.rbMasculin) sexe = "Masculin";

        Bundle bundle = new Bundle();
        bundle.putDouble("IMC", poids / (taille * taille));
        bundle.putDouble("POIDS", poids);
        bundle.putDouble("TAILLE", taille);
        bundle.putInt("AGE", age);
        bundle.putString("SEXE", sexe);
        ResultatFragment fragment = new ResultatFragment();
        fragment.setArguments(bundle);
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment).addToBackStack(null).commit();
    }
}

