package br.com.edl20262.aplicacoes;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.StringTokenizer;
import java.util.TreeSet;

public class Main {
    public static void main(String[] args) throws Exception {
        BufferedReader leitor = new BufferedReader(
                new InputStreamReader(System.in)
        );

        int quantidade = Integer.parseInt(leitor.readLine());
        TreeSet<Integer> catalogo = new TreeSet<>();         //utiliza TreeSet para armazenar as versões publicadas
        StringBuilder saida = new StringBuilder();          //saída para armazenar as versões instaladas

        for (int i = 0; i < quantidade; i++) {     //laço que repete a leitura
            StringTokenizer entrada = new StringTokenizer(leitor.readLine()); //divide a linha em tokens
            String acontecimento = entrada.nextToken();   //lê o primeiro token da linha, indicando o tipo de acontecimento
            int versao = Integer.parseInt(entrada.nextToken());   //lê o segundo token da linha, indicando a versão do software
            
            //condicionais para verificar o tipo de acontecimento e realizar a ação correspondente
            if (acontecimento.equals("PUBLICAR")) {     //se é "PUBLICAR", adiciona a versão ao catálogo
                catalogo.add(versao);                   
            } else if (acontecimento.equals("RETIRAR")) { //se é "RETIRAR", remover a versão do catálogo
                catalogo.remove(versao);                
            } else if (acontecimento.equals("INSTALAR")) { //se é "INSTALAR", método floor() para encontrar a maior versão (>) publicada que seja menor ou igual (<=) à versão solicitada
               
                Integer escolhida = catalogo.floor(versao); //utiliza o método floor() para encontrar a maior versão (>) publicada que seja menor ou igual (<=) à versão solicitada

                //se null, nenhuma versão compatível
                if (escolhida == null) {
                    saida.append("INCOMPATIVEL\n");
                } else {
                    saida.append(escolhida).append('\n');
                }
            }
        }

        System.out.print(saida);
    }
}