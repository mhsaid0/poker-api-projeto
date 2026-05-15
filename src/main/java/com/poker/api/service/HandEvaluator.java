package com.poker.api.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.springframework.stereotype.Service;

import com.poker.api.model.Card;
import com.poker.api.model.HandResult;
import com.poker.api.model.enums.HandRank;

@Service
public class HandEvaluator {
    
    public HandResult evaluate(List<Card> cards){
        
        List<Integer> valores = new ArrayList<>();
        for (Card card : cards){
            valores.add(card.getValor().getValor());
        }
        valores.sort(Collections.reverseOrder());

        Map <Integer, Integer> countMap = new HashMap<>();

        for (int v : valores){
            countMap.put(v, countMap.getOrDefault(v, 0) + 1);
        }

        Map<String, List<Integer>> suitMap = new HashMap<>();
        for (Card c : cards){
            String naipe = c.getNaipe().name();
            suitMap.putIfAbsent(naipe, new ArrayList<>());
            suitMap.get(naipe).add(c.getValor().getValor());
        }

        for (List<Integer> suited : suitMap.values()){
            if (suited.size() >= 5){

                Set<Integer> set = new TreeSet<>(suited);

                if(set.contains(14)) set.add(1);

                List<Integer> lista = new ArrayList<>(set);
                Collections.sort(lista);

                int seq = 0;
                int last = - 1;

                for (int v : lista){
                    if (last != -1 && v == last + 1){
                    seq++;
                    if (seq >= 4){

                        int high = v;

                        if (high == 14){
                            return new HandResult(HandRank.ROYAL_FLUSH, List.of(14));
                        }
                        return new HandResult(HandRank.STRAIGHT_FLUSH, List.of(high));
                    }
                } else {
                    seq = 0;
                }
                last = v;
                }
            }
        }

        for (Map.Entry<Integer, Integer> e : countMap.entrySet()){
            if (e.getValue() == 4){
                
                int quad = e.getKey();

                for (int v : valores){
                    if (v != quad){
                        return new HandResult(HandRank.FOUR_OF_A_KIND, List.of(quad, v));
                    }
                }
            }
        }

        List<Integer> threes = new ArrayList<>();
        List<Integer> pairs = new ArrayList<>();

        for (Map.Entry<Integer, Integer> e : countMap.entrySet()){
            if (e.getValue() == 3) threes.add(e.getKey());
            else if (e.getValue() == 2) pairs.add(e.getKey());
        }

        if (!threes.isEmpty()){
            threes.sort(Collections.reverseOrder());
            int three = threes.get(0);

            List<Integer> possiveis = new ArrayList<>(pairs);

            if (threes.size() > 1) {
                possiveis.add(threes.get(1));
            }

            if (!possiveis.isEmpty()){
                possiveis.sort(Collections.reverseOrder());
                return new HandResult( HandRank.FULL_HOUSE, List.of(three, possiveis.get(0)));
            }
        }

        for (List<Integer> suited : suitMap.values()){
            if (suited.size() >= 5){
                Collections.sort(suited, Collections.reverseOrder());
                suited.sort (Collections.reverseOrder());
                return new HandResult(HandRank.FLUSH,suited.subList(0,5));
            }
        }

        Set<Integer> set = new TreeSet<>(valores);
        if (set.contains(14)) set.add(1);

        List<Integer> lista = new ArrayList<>(set);
        Collections.sort(lista);

        int seq = 0;
        int last = -1;

        for (int v : lista){
            if (last != -1 && v == last + 1){
                seq++;
                if (seq >= 4){
                    return new HandResult(HandRank.STRAIGHT, List.of(v));
                }
            } else {
                seq = 0;
            }
            last = v;
        }

        if (!threes.isEmpty()){

            int three = Collections.max(threes);

            List<Integer> kickers = new ArrayList<>();
            for (int v : valores){
                if (v != three) kickers.add(v);
            }

            return new HandResult(HandRank.THREE_OF_A_KIND, List.of(three, kickers.get(0), kickers.get(1)));
        }

        if (pairs.size() >= 2){

            pairs.sort(Collections.reverseOrder());

            int highPair = pairs.get(0);
            int lowPair = pairs.get(1);

            for (int v : valores){
                if(v != highPair && v != lowPair){
                    return new HandResult(HandRank.TWO_PAIR, List.of(highPair, lowPair, v));
                }
            }
        }

        if (pairs.size() == 1){

            int pair = pairs.get(0);

            List<Integer> kickers = new ArrayList<>();
            for (int v : valores){
                if (v != pair) kickers.add(v);
            }

            return new HandResult(HandRank.PAIR, List.of(pair, kickers.get(0), kickers. get(1), kickers.get(2)));
        }

        return new HandResult(HandRank.HIGH_CARD, valores.subList(0, 5));
    }
}