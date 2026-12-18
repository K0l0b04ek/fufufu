package com.example.elements;

import com.codeborne.selenide.SelenideElement;

import java.io.File;

/** Обёртка над &lt;input type="file"&gt;. */
public class FileInput extends BaseElement {

    public FileInput(SelenideElement root) {
        super(root);
    }

    public void upload(File file) {
        root().uploadFile(file);
    }
}
