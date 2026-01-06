package com.LuceneUtils;

import com.Parsers.ParsedLog;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.TextField;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.LongPoint;
import org.apache.lucene.document.StoredField;
import org.apache.lucene.document.StringField;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.FSDirectory;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

public class LuceneIndexer {

    private final IndexWriter writer;

    private static final Set<String> RESERVED_FIELDS = Set.of(
            "hostname", "program", "timestamp", "raw");
    private static final Set<String> UNIQUE_FIELS = Set.of(
            "type", "Level", "res", "source");

    public LuceneIndexer(String indexDir) throws IOException {
        FSDirectory dir = FSDirectory.open(Path.of(indexDir));

        IndexWriterConfig config = new IndexWriterConfig(new StandardAnalyzer());
        config.setOpenMode(IndexWriterConfig.OpenMode.CREATE_OR_APPEND);

        writer = new IndexWriter(dir, config);
    }

    public void indexLog(ParsedLog log, String rawLine) throws IOException {
        Document doc = new Document();

        doc.add(new LongPoint("ts", log.epochMillis));
        doc.add(new StoredField("ts", log.epochMillis));
        doc.add(new StringField("timestamp", log.timestamp, Field.Store.YES));
        doc.add(new TextField("hostname", log.hostname, Field.Store.YES));
        doc.add(new TextField("program", log.program, Field.Store.YES));
        doc.add(new TextField("message", log.message, Field.Store.YES));
        doc.add(new TextField("raw", rawLine, Field.Store.YES));
        for (Map.Entry<String, String> e : log.kvFields.entrySet()) {
            String key = e.getKey();
            String value = e.getValue();

            if (value == null || RESERVED_FIELDS.contains(key)) {
                continue;
            }
            if (UNIQUE_FIELS.contains(key) ) {
                doc.add(new StringField(key, value, Field.Store.YES));
            } else {
                doc.add(new TextField(key, value, Field.Store.YES));
            }
        }
        writer.addDocument(doc);
    }

    public void commit() throws IOException {
        writer.commit();
    }

    public void close() throws IOException {
        writer.close();
    }
}
