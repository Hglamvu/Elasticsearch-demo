    package com.example.elasticsearch;

    import java.io.IOException;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.Map;

    import org.apache.http.HttpHost;
    import org.elasticsearch.action.search.SearchRequest;
    import org.elasticsearch.action.search.SearchResponse;
    import org.elasticsearch.client.RequestOptions;
    import org.elasticsearch.client.RestClient;
    import org.elasticsearch.client.RestClientBuilder;
    import org.elasticsearch.client.RestHighLevelClient;
    import org.elasticsearch.index.query.QueryBuilders;
    import org.elasticsearch.search.SearchHit;
    import org.elasticsearch.search.builder.SearchSourceBuilder;
    import org.elasticsearch.search.suggest.Suggest;
    import org.elasticsearch.search.suggest.SuggestBuilder;
    import org.elasticsearch.search.suggest.SuggestBuilders;
    import org.elasticsearch.search.suggest.term.TermSuggestion;

    public class ElasticsearchService {
        private RestHighLevelClient client;
        private static final String INDEX_NAME = "vietnamese_products";

        //create connection to port 9200 
        public ElasticsearchService() {
            this.client = new RestHighLevelClient(
                RestClient.builder(new HttpHost("localhost", 9200, "http"))
            );
        }
        //auto complete  
        public List<String> autoComplete(String prefix) throws IOException {
            System.out.println("Auto-completing for:" + prefix + " ");

            SearchRequest searchRequest = new SearchRequest(INDEX_NAME);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

            searchSourceBuilder.query(
                QueryBuilders.matchQuery("name.autocomplete", prefix)
            );
            searchSourceBuilder.fetchSource(new String[]{"name"}, null);
            searchSourceBuilder.size(5);

            searchRequest.source(searchSourceBuilder);
            
            SearchResponse response = client.search(searchRequest,RequestOptions.DEFAULT);

            List<String> suggestions = new ArrayList<>();
            for (SearchHit hit : response.getHits().getHits()) {
                Map<String, Object> source = hit.getSourceAsMap();
                suggestions.add(source.get("name").toString()); 
            }
            return suggestions;
        }
        //Fuzzy Search (Did You Mean)
        public List<String> fuzzySearch(String text) throws IOException {
            System.out.println("Fuzzy Search for: '" + text + "'");
            
            SearchRequest searchRequest = new SearchRequest(INDEX_NAME);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            
            searchSourceBuilder.query(
                QueryBuilders.fuzzyQuery("name", text).fuzziness(org.elasticsearch.common.unit.Fuzziness.AUTO)
            );
            searchSourceBuilder.fetchSource(new String[]{"name"}, null);
            searchSourceBuilder.size(3);
            
            searchRequest.source(searchSourceBuilder);
            
            SearchResponse response = client.search(searchRequest, RequestOptions.DEFAULT);
            
            List<String> suggestions = new ArrayList<>();
            for (SearchHit hit : response.getHits().getHits()) {
                Map<String, Object> source = hit.getSourceAsMap();
                suggestions.add(source.get("name").toString());
            }
            
            return suggestions;
        }
        //Term Suggestion
        public List<String> termSuggester(String text) throws IOException {
            System.out.println("Term Suggester cho: '" + text + "'");
            
            SearchRequest searchRequest = new SearchRequest(INDEX_NAME);
            
            SuggestBuilder suggestBuilder = new SuggestBuilder();
            suggestBuilder.addSuggestion("term_suggest", 
                SuggestBuilders.termSuggestion("name").text(text).size(3)
            );
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            searchSourceBuilder.suggest(suggestBuilder);
            searchRequest.source(searchSourceBuilder); 

            SearchResponse response = client.search(searchRequest, RequestOptions.DEFAULT);

            List<String> suggestions = new ArrayList<>();
            TermSuggestion termSuggestion = response.getSuggest().getSuggestion("term_suggest");
            for (TermSuggestion.Entry entry : termSuggestion.getEntries()) {
                for (TermSuggestion.Entry.Option option : entry.getOptions()) {
                    suggestions.add(option.getText().toString());
                }
            }
            return suggestions;
        }
        //4. Multi Match Search
        public List<String> searchProducts(String query) throws IOException {
            System.out.println("Tìm kiếm sản phẩm: '" + query + "'");
            
            SearchRequest searchRequest = new SearchRequest(INDEX_NAME);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            
            searchSourceBuilder.query(
                QueryBuilders.multiMatchQuery(query, "name", "description", "brand")
                    .fuzziness("AUTO")
            );
            searchSourceBuilder.fetchSource(new String[]{"name", "price", "brand"}, null);
            searchSourceBuilder.size(5);
            
            searchRequest.source(searchSourceBuilder);
            
            SearchResponse response = client.search(searchRequest, RequestOptions.DEFAULT);
            
            List<String> results = new ArrayList<>();
            for (SearchHit hit : response.getHits().getHits()) {
                Map<String, Object> source = hit.getSourceAsMap();
                String result = String.format("%s - %s - %,d VNĐ", 
                    source.get("name"), 
                    source.get("brand"),
                    ((Number) source.get("price")).longValue()
                );
                results.add(result);
            }
            
            return results;
        }

        public void close() throws IOException {
            if (client != null) {
                client.close();
            }
        }
    }