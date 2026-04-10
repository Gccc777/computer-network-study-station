package com.learning.platform.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

/**
 * PDF文本提取服务
 * 用于从PDF文件中提取文本内容，供AI分析使用
 */
@Service
@Slf4j
public class PdfTextExtractorService {

    /**
     * 从PDF文件中提取文本
     * 
     * @param pdfFile PDF文件
     * @return 提取的文本内容
     * @throws IOException 如果读取PDF失败
     */
    public String extractText(File pdfFile) throws IOException {
        log.info("开始提取PDF文本: {}", pdfFile.getName());
        
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            
            // 设置提取选项
            stripper.setSortByPosition(true); // 按位置排序
            stripper.setStartPage(1);
            stripper.setEndPage(document.getNumberOfPages());
            
            String text = stripper.getText(document);
            
            log.info("PDF文本提取成功: {} 页, {} 字符", 
                    document.getNumberOfPages(), 
                    text.length());
            
            return text;
        } catch (IOException e) {
            log.error("PDF文本提取失败: {}", pdfFile.getName(), e);
            throw e;
        }
    }

    /**
     * 从PDF文件路径中提取文本
     * 
     * @param pdfFilePath PDF文件路径
     * @return 提取的文本内容
     * @throws IOException 如果读取PDF失败
     */
    public String extractText(String pdfFilePath) throws IOException {
        File pdfFile = new File(pdfFilePath);
        if (!pdfFile.exists()) {
            throw new IOException("PDF文件不存在: " + pdfFilePath);
        }
        return extractText(pdfFile);
    }

    /**
     * 检查文件是否为PDF
     * 
     * @param filename 文件名
     * @return 是否为PDF文件
     */
    public boolean isPdfFile(String filename) {
        return filename != null && filename.toLowerCase().endsWith(".pdf");
    }
}
