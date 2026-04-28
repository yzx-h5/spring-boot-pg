package com.example.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Service
public class JsonService {

    private final ObjectMapper mapper = new ObjectMapper();
    
    /**
     * 从 classpath 加载资源文件并提取数据到 Excel
     */
    public Map<String, Object> extractFromResources() throws Exception {
        InputStream jsonIn = loadResource("static/data.json");
        InputStream configIn = loadResource("static/config.properties");
        return extractData(jsonIn, configIn);
    }
    
    /**
     * 从 classpath 加载资源文件
     */
    private InputStream loadResource(String path) throws Exception {
        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            throw new FileNotFoundException("资源文件未找到: " + path);
        }
        return resource.getInputStream();
    }

    /**
     * 从 JSON 文件中根据配置提取数据
     */
    public Map<String, Object> extractData(InputStream jsonInputStream, InputStream configInputStream) throws Exception {
        JsonNode root = mapper.readTree(jsonInputStream);

        Properties props = new Properties();
        props.load(configInputStream);

        Map<String, Object> result = new HashMap<>();
        for (String k : props.stringPropertyNames()) {
            String path = props.getProperty(k).trim();
            if (!path.isEmpty()) {
                result.put(k, extractByPath(root, path));
            }
        }

        return result;
    }

    /**
     * 将提取的数据写入 Excel 文件
     */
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

    /**
     * 根据点分隔路径提取 JSON 值,支持 `name` 和 `name[index]` 形式
     */
    private Object extractByPath(JsonNode root, String path) {
        JsonNode current = root;
        String[] parts = path.split("\\.");
        for (String part : parts) {
            if (current == null) return null;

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

        if (current == null) return null;
        if (current.isValueNode()) return current.asText();
        return mapper.convertValue(current, Object.class);
    }
}
