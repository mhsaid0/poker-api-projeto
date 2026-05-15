package com.poker.api.model;

import java.util.List;

import com.poker.api.model.enums.HandRank;

public class HandResult implements Comparable<HandResult> {
    
    private HandRank rank;
    private List<Integer> valoresOrdenados;

    public HandResult(HandRank rank, List<Integer> valoresOrdenados){
        this.rank = rank;
        this.valoresOrdenados = valoresOrdenados;
    }

    public HandRank getRank(){
        return rank;
    }

    public List<Integer> getValoresOrdenados(){
        return valoresOrdenados;
    }

    @Override
    public int compareTo(HandResult other){

        if (this.rank != other.rank){
            return this.rank.ordinal() - other.rank.ordinal();
        }

        for (int i = 0; i < Math.min(this.valoresOrdenados.size(), other.valoresOrdenados.size()); i++){
            int diff = this.valoresOrdenados.get(i) - other.valoresOrdenados.get(i);
            if (diff != 0) return diff;
        }

        return 0;
    }
}
