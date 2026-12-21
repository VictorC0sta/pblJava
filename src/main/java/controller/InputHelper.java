package controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

final class InputHelper {
    private Scanner scanner;

    InputHelper(Scanner scanner) {
        setScanner(scanner);
    }

    void setScanner(Scanner scanner) {
        this.scanner = java.util.Objects.requireNonNull(scanner, "Scanner não pode ser nulo.");
    }

    Scanner getScanner() {
        return scanner;
    }

    String lerLinha() {
        return scanner.nextLine();
    }

    int lerInteiroPositivo(String campo) {
        while (true) {
            try {
                String input = lerLinha().trim();
                if (input.isEmpty()) {
                    System.out.print("'" + campo + "' não pode ser vazio. Digite novamente: ");
                    continue;
                }
                int valor = Integer.parseInt(input);
                if (valor <= 0) {
                    System.out.print("'" + campo + "' deve ser um número positivo. Digite novamente: ");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida para '" + campo + "'. Deve ser um número inteiro. Digite novamente: ");
            }
        }
    }

    int lerInteiroNaoNegativo(String campo) {
        while (true) {
            try {
                String input = lerLinha().trim();
                if (input.isEmpty()) {
                    System.out.print("'" + campo + "' não pode ser vazio se um número é esperado. Digite 0 ou um valor positivo: ");
                    continue;
                }
                int valor = Integer.parseInt(input);
                if (valor < 0) {
                    System.out.print("'" + campo + "' não pode ser negativo. Digite 0 ou um valor positivo: ");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida para '" + campo + "'. Deve ser um número inteiro. Digite novamente: ");
            }
        }
    }

    int lerAvaliacaoOuZero() {
        return lerAvaliacaoNoIntervalo(0, 5);
    }

    int lerAvaliacao() {
        return lerAvaliacaoNoIntervalo(1, 5);
    }

    boolean lerSimNao() {
        while (true) {
            String input = lerLinha().trim().toUpperCase();
            if (input.equals("S")) return true;
            if (input.equals("N")) return false;
            System.out.print("Opção inválida. Por favor, digite S para Sim ou N para Não: ");
        }
    }

    List<String> lerLista(String campoLabel) {
        while (true) {
            String input = lerLinha().trim();
            if (input.isBlank()) {
                return new ArrayList<>();
            }

            List<String> items = Arrays.stream(input.split(","))
                    .map(String::trim)
                    .filter(item -> !item.isEmpty())
                    .collect(Collectors.toList());

            if (items.isEmpty() && !campoLabel.toLowerCase().contains("opcional")) {
                System.out.print("'" + campoLabel.replaceFirst("\\s*\\(.*?\\):*$", "").trim() +
                        "' requer pelo menos um item válido. Digite novamente: ");
                continue;
            }
            return items;
        }
    }

    String validarCampoVazio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo '" + campo + "' não pode estar vazio.");
        }
        return valor.trim();
    }

    void validarAnoEncerramento(int anoLancamento, int anoEncerramento) {
        if (anoEncerramento != 0 && anoEncerramento < anoLancamento) {
            throw new IllegalArgumentException("O ano de encerramento (" + anoEncerramento +
                    ") não pode ser anterior ao ano de lançamento (" + anoLancamento + ").");
        }
    }

    private int lerAvaliacaoNoIntervalo(int minimo, int maximo) {
        while (true) {
            try {
                String input = lerLinha().trim();
                if (input.isEmpty()) {
                    System.out.print("Avaliação não pode ser vazia. Digite um número entre " + minimo + " e " + maximo + ": ");
                    continue;
                }
                int avaliacao = Integer.parseInt(input);
                if (avaliacao < minimo || avaliacao > maximo) {
                    System.out.print("Avaliação deve ser entre " + minimo + " e " + maximo + ". Digite novamente: ");
                    continue;
                }
                return avaliacao;
            } catch (NumberFormatException e) {
                System.out.print("Valor inválido. Digite um número entre " + minimo + " e " + maximo + ": ");
            }
        }
    }
}
