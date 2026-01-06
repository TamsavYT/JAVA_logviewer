package com.LuceneUtils;

import com.AppUtils.TimeUtils;
import com.Logger.Logger;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.LongPoint;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Query;



public class QueryBuilder {
    protected static Query buildQuery(String textQuery, String timeRange, String type) throws ParseException {
        BooleanQuery.Builder builder = new BooleanQuery.Builder();
        StandardAnalyzer analyzer = new StandardAnalyzer();
        if(textQuery != null && !textQuery.trim().isEmpty()){
            QueryParser parser = new QueryParser(type, analyzer);
            Query q = parser.parse(QueryParser.escape(textQuery));
            builder.add(q, BooleanClause.Occur.MUST);
        }
        if (timeRange != null && !timeRange.trim().isEmpty()) {
            try {
                long[] range = TimeUtils.parseRange(timeRange);
                Query timeQuery = LongPoint.newRangeQuery(
                        "ts",
                        range[0],
                        range[1]
                );
                builder.add(timeQuery, BooleanClause.Occur.MUST);
                Logger.log(timeRange);
            } catch (Exception e) {
                Logger.log("Invalid time range ignored: " + timeRange);
            }
        }
        return builder.build();

    }

}
