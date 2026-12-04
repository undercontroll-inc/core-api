package com.undercontroll.application.port.out;

import java.util.OptionalInt;

public interface PdfInspectorGateway {

    OptionalInt pageCount(byte[] pdf);
}
