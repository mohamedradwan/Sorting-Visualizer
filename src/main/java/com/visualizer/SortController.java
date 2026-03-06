package com.visualizer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.util.*;
import java.util.stream.Collectors;

public class SortController {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/sort", new SortHandler());
        server.setExecutor(null);
        System.out.println("Backend server started on port 8080");
        server.start();
    }

    static class SortHandler implements HttpHandler {
        private static final StepConsumer NOOP_CONSUMER = (type, idx1, idx2) -> {
        };

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                InputStream is = exchange.getRequestBody();
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                String body = reader.lines().collect(Collectors.joining());

                System.out.println("Received: " + body);

                ObjectMapper mapper = new ObjectMapper();
                JsonNode rootNode = mapper.readTree(body);

                List<String> algorithms = new ArrayList<>();
                if (rootNode.has("algorithms")) {
                    for (JsonNode node : rootNode.get("algorithms")) {
                        algorithms.add(node.asText());
                    }
                }

                String inputType = rootNode.has("inputType") ? rootNode.get("inputType").asText() : "generated";
                String pattern = rootNode.has("pattern") ? rootNode.get("pattern").asText() : "random";
                int[] customArray = null;
                if (rootNode.has("customArray")) {
                    ArrayNode arrayNode = (ArrayNode) rootNode.get("customArray");
                    customArray = new int[arrayNode.size()];
                    for (int i = 0; i < arrayNode.size(); i++) {
                        customArray[i] = arrayNode.get(i).asInt();
                    }
                    System.out.println("Received customArray of size: " + customArray.length);
                }
                System.out.println("Input Type: " + inputType);
                System.out.println("Pattern: " + pattern);

                int runs = rootNode.path("runs").asInt(1);
                int size = rootNode.path("size").asInt(50);

                // Stream the response using JsonGenerator
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, 0); // chunked transfer
                OutputStream os = exchange.getResponseBody();
                JsonFactory factory = new JsonFactory();
                JsonGenerator gen = factory.createGenerator(os);

                gen.writeStartObject();
                gen.writeNumberField("size", size);
                String modeLabel = inputType.equals("csv") ? "CSV"
                        : pattern.substring(0, 1).toUpperCase() + pattern.substring(1).replace("_", " ");
                gen.writeStringField("mode", modeLabel);

                gen.writeObjectFieldStart("results");

                Sorts sorts = new Sorts();

                for (String algo : algorithms) {
                    double totalRuntime = 0;
                    long totalComparisons = 0;
                    long totalInterchanges = 0;
                    int[] firstRunArray = null;

                    for (int r = 0; r < runs; r++) {
                        int[] arr;
                        if (inputType.equals("csv") && customArray != null) {
                            arr = Arrays.copyOf(customArray, customArray.length);
                        } else {
                            if (pattern.equals("sorted")) {
                                arr = generateSortedArray(size);
                            } else if (pattern.equals("inversely_sorted")) {
                                arr = generateInverselySortedArray(size);
                            } else {
                                arr = generateRandomArray(size);
                            }
                        }

                        if (r == 0)
                            firstRunArray = Arrays.copyOf(arr, arr.length);

                        boolean isSampleRun = (r == 0);
                        SortStats stats;

                        if (isSampleRun) {
                            gen.writeObjectFieldStart(algo);
                            gen.writeObjectFieldStart("sampleRun");
                            gen.writeArrayFieldStart("initialArray");
                            for (int val : firstRunArray) {
                                gen.writeNumber(val);
                            }
                            gen.writeEndArray();

                            gen.writeArrayFieldStart("steps");
                            final int MAX_STEPS = 100_000;
                            final int FLUSH_INTERVAL = 5_000;
                            final int[] stepCount = { 0 };
                            StepConsumer streamConsumer = (type, idx1, idx2) -> {
                                stepCount[0]++;
                                if (stepCount[0] <= MAX_STEPS) {
                                    gen.writeStartObject();
                                    gen.writeNumberField("type", type);
                                    gen.writeNumberField("idx1", idx1);
                                    gen.writeNumberField("idx2", idx2);
                                    gen.writeEndObject();
                                    if (stepCount[0] % FLUSH_INTERVAL == 0) {
                                        gen.flush();
                                    }
                                }
                            };

                            stats = runSort(sorts, algo, arr, streamConsumer);

                            gen.writeEndArray(); 
                            gen.writeNumberField("totalSteps", stepCount[0]);
                            gen.writeBooleanField("stepsCapped", stepCount[0] > MAX_STEPS);

                            // Write sample run stats
                            gen.writeNumberField("runtime", stats.getRuntime());
                            gen.writeNumberField("comparisons", stats.getComparisons());
                            gen.writeNumberField("interchanges", stats.getInterchanges());

                            gen.writeEndObject(); 
                           
                        } else {
                            stats = runSort(sorts, algo, arr, NOOP_CONSUMER);
                        }

                        totalRuntime += stats.getRuntime();
                        totalComparisons += stats.getComparisons();
                        totalInterchanges += stats.getInterchanges();
                    }

                    gen.writeNumberField("avgRuntime", totalRuntime / (double) runs);
                    gen.writeNumberField("avgComparisons", totalComparisons / (double) runs);
                    gen.writeNumberField("avgInterchanges", totalInterchanges / (double) runs);

                    gen.writeEndObject(); 
                }

                gen.writeEndObject(); 
                gen.writeEndObject(); 
                gen.flush();
                gen.close();
                os.close();
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }

        private SortStats runSort(Sorts sorts, String algo, int[] arr, StepConsumer consumer) throws IOException {
            if (algo.equalsIgnoreCase("bubble")) {
                return sorts.bubbleSort(arr, consumer);
            } else if (algo.equalsIgnoreCase("selection")) {
                return sorts.selectionSort(arr, consumer);
            } else if (algo.equalsIgnoreCase("insertion")) {
                return sorts.insertionSort(arr, consumer);
            } else if (algo.equalsIgnoreCase("heap")) {
                return sorts.heapSort(arr, consumer);
            } else if (algo.equalsIgnoreCase("quick")) {
                return sorts.quickSort(arr, consumer);
            } else if (algo.equalsIgnoreCase("merge")) {
                return sorts.mergeSort(arr, consumer);
            }
            return new SortStats(0, 0, 0);
        }

        private int[] generateRandomArray(int size) {
            int[] arr = new int[size];
            Random rand = new Random();
            for (int i = 0; i < size; i++) {
                arr[i] = rand.nextInt(100) + 1;
            }
            return arr;
        }

        private int[] generateSortedArray(int size) {
            int[] arr = generateRandomArray(size);
            Arrays.sort(arr);
            return arr;
        }

        private int[] generateInverselySortedArray(int size) {
            int[] arr = generateSortedArray(size);
            for (int i = 0; i < arr.length / 2; i++) {
                int temp = arr[i];
                arr[i] = arr[arr.length - 1 - i];
                arr[arr.length - 1 - i] = temp;
            }
            return arr;
        }
    }
}
