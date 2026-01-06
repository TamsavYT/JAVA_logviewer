package com.LuceneUtils;


import com.Logger.Logger;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LuceneSearcher {

    private final IndexSearcher searcher;


    public LuceneSearcher(String indexPath) throws IOException {
        Directory dir = FSDirectory.open(Path.of(indexPath));
        DirectoryReader reader = DirectoryReader.open(dir);
        this.searcher = new IndexSearcher(reader);
    }

    public List<Document> search(String queryText, String timeRange, String type, int limit) throws Exception {
        Query query = QueryBuilder.buildQuery(queryText, timeRange, type);
        Logger.log(type);

        TopDocs hits = searcher.search(query, limit);
        List<Document> results = new ArrayList<>();
        for (ScoreDoc sd : hits.scoreDocs) {
            results.add(searcher.doc(sd.doc));
        }
        return results;
    }
}
