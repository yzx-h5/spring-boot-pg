package com.example.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class JsonExtractService {

    private final ObjectMapper mapper = new ObjectMapper();

    public Map<String, Object> extractFromResources() throws Exception {
        InputStream jsonIn = loadResource("static/data.json");
        InputStream configIn = loadResource("static/config.properties");
        return extractData(jsonIn, configIn);
    }

    public Map<String, Object> extractData(InputStream jsonInputStream, InputStream configInputStream) throws Exception {
        JsonNode root = mapper.readTree(jsonInputStream);

        Properties props = new Properties();
        props.load(configInputStream);

        Map<String, Object> result = new HashMap<>();
        for (String key : props.stringPropertyNames()) {
            String path = props.getProperty(key).trim();
            if (!path.isEmpty()) {
                result.put(key, extractByPath(root, path));
            }
        }

        return result;
    }

    public void writeToExcel(Map<String, Object> data, OutputStream outputStream) throws Exception {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Extraction");
            int rowIdx = 0;
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                Row row = sheet.createRow(rowIdx++);
                Cell keyCell = row.createCell(0);
                keyCell.setCellValue(entry.getKey());

                Cell valueCell = row.createCell(1);
                Object value = entry.getValue();
                valueCell.setCellValue(value != null ? value.toString() : "");
            }

            workbook.write(outputStream);
        }
    }

    private InputStream loadResource(String path) throws Exception {
        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            throw new FileNotFoundException("资源文件未找到: " + path);
        }
        return resource.getInputStream();
    }

    private Object extractByPath(JsonNode root, String path) {
        JsonNode current = root;
        String[] parts = path.split("\\.");
        for (String part : parts) {
            if (current == null) {
                return null;
            }

            if (part.matches(".+\\[\\d+]")) {
                String fieldName = part.substring(0, part.indexOf('['));
                int index = Integer.parseInt(part.substring(part.indexOf('[') + 1, part.indexOf(']')));
                current = current.get(fieldName);
                if (current != null && current.isArray() && current.size() > index) {
                    current = current.get(index);
                } else {
                    return null;
                }
            } else {
                current = current.get(part);
            }
        }

        if (current == null) {
            return null;
        }
        if (current.isValueNode()) {
            return current.asText();
        }
        return mapper.convertValue(current, Object.class);
    }
}
