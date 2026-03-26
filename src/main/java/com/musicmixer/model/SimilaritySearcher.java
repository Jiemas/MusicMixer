package com.musicmixer.model;

import java.io.IOException;
import java.util.Map;
import java.util.Arrays;

import ai.onnxruntime.*;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class SimilaritySearcher {
    private OrtEnvironment env;
    private OrtSession session;
    HuggingFaceTokenizer tokenizer;

    public SimilaritySearcher() throws OrtException, IOException {
        // -------------------------------
        // Load ONNX model from resources
        // -------------------------------
        InputStream modelStream = getClass().getClassLoader()
                .getResourceAsStream("model/model.onnx");
        if (modelStream == null) {
            throw new RuntimeException("ONNX model not found in resources!");
        }

        Path tempModelFile = Files.createTempFile("model", ".onnx");
        tempModelFile.toFile().deleteOnExit();
        Files.copy(modelStream, tempModelFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        env = OrtEnvironment.getEnvironment();
        session = env.createSession(tempModelFile.toString(), new OrtSession.SessionOptions());

        // -------------------------------
        // Load tokenizer from resources
        // -------------------------------
        InputStream tokenizerStream = getClass().getClassLoader()
                .getResourceAsStream("model/tokenizer.json");
        if (tokenizerStream == null) {
            throw new RuntimeException("Tokenizer not found in resources!");
        }

        Path tempTokenizerFile = Files.createTempFile("tokenizer", ".json");
        tempTokenizerFile.toFile().deleteOnExit();
        Files.copy(tokenizerStream, tempTokenizerFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        // Use Tokenizer.fromFile for a local tokenizer.json
        tokenizer = HuggingFaceTokenizer.newInstance(tempTokenizerFile);
    }

    public float[] embed(String text) throws OrtException {
        // 1. tokenize text → input_ids, attention_mask
        var encoding = tokenizer.encode(text);
        long[][] inputIdsArray = new long[][] { encoding.getIds() };
        long[][] attentionMaskArray = new long[][] { encoding.getAttentionMask() };
        
        // 1b. create token_type_ids array (all zeros for single sequence)
        long[][] tokenTypeIdsArray = new long[inputIdsArray.length][inputIdsArray[0].length];
        for (int i = 0; i < tokenTypeIdsArray.length; i++) {
            Arrays.fill(tokenTypeIdsArray[i], 0);
        }

        // 2. create ONNX tensors
        OnnxTensor inputIds = OnnxTensor.createTensor(env, inputIdsArray);
        OnnxTensor attentionMask = OnnxTensor.createTensor(env, attentionMaskArray);
        OnnxTensor tokenTypeIds = OnnxTensor.createTensor(env, tokenTypeIdsArray);

        // 3. run model with all required inputs
        Map<String, OnnxTensor> inputs = Map.of(
            "input_ids", inputIds,
            "attention_mask", attentionMask,
            "token_type_ids", tokenTypeIds
        );

        OrtSession.Result result = session.run(inputs);

        // 4. extract embeddings
        float[][][] output = (float[][][]) result.get(0).getValue();

        // 5. mean pooling
        float[] embedding = meanPool(output, attentionMaskArray);

        // 6. close tensors and session result to avoid memory leaks
        inputIds.close();
        attentionMask.close();
        tokenTypeIds.close();
        result.close();

        return embedding;
    }

    private float[] meanPool(float[][][] tokenEmbeddings, long[][] mask) {
        int dim = tokenEmbeddings[0][0].length;
        float[] result = new float[dim];

        int count = 0;

        for (int i = 0; i < tokenEmbeddings[0].length; i++) {
            if (mask[0][i] == 1) {
                for (int j = 0; j < dim; j++) {
                    result[j] += tokenEmbeddings[0][i][j];
                }
                count++;
            }
        }

        for (int j = 0; j < dim; j++) {
            result[j] /= count;
        }

        return result;
    }

    static public double cosine(float[] a, float[] b) {
        double dot = 0, normA = 0, normB = 0;

        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public double compare(String s1, String s2) throws OrtException {
      return cosine(embed(s1), embed(s2));
    }
}