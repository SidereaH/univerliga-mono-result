package com.univerliga.feedback.seed;

import com.univerliga.feedback.config.AppProperties;
import com.univerliga.feedback.model.Category;
import com.univerliga.feedback.model.ContextType;
import com.univerliga.feedback.model.Polarity;
import com.univerliga.feedback.model.Review;
import com.univerliga.feedback.model.Sentiment;
import com.univerliga.feedback.model.Subcategory;
import com.univerliga.feedback.repository.CategoryRepository;
import com.univerliga.feedback.repository.ReviewRepository;
import com.univerliga.feedback.repository.SubcategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

@Component
public class DevSeedRunner implements CommandLineRunner {

    private final AppProperties appProperties;
    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final ReviewRepository reviewRepository;

    public DevSeedRunner(AppProperties appProperties,
                         CategoryRepository categoryRepository,
                         SubcategoryRepository subcategoryRepository,
                         ReviewRepository reviewRepository) {
        this.appProperties = appProperties;
        this.categoryRepository = categoryRepository;
        this.subcategoryRepository = subcategoryRepository;
        this.reviewRepository = reviewRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!appProperties.isDev()) {
            return;
        }
        seedCategoriesAndSubcategories();
        seedReviews();
    }

    private void seedCategoriesAndSubcategories() {
        if (categoryRepository.count() > 0) {
            return;
        }

        OffsetDateTime now = OffsetDateTime.now();
        Map<String, String> categories = Map.of(
                "cat_communication", "Коммуникация",
                "cat_execution", "Исполнение",
                "cat_collaboration", "Сотрудничество"
        );

        categories.forEach((id, name) -> {
            Category category = new Category();
            category.setId(id);
            category.setName(name);
            category.setActive(true);
            category.setCreatedAt(now);
            category.setUpdatedAt(now);
            categoryRepository.save(category);
        });

        List<SubSeed> subs = List.of(
                new SubSeed("sub_communication_good", "cat_communication", "Доброжелательная коммуникация", Polarity.POSITIVE),
                new SubSeed("sub_feedback_clear", "cat_communication", "Ясная обратная связь", Polarity.POSITIVE),
                new SubSeed("sub_rude", "cat_communication", "Грубость", Polarity.NEGATIVE),
                new SubSeed("sub_silent", "cat_communication", "Молчание в критичных моментах", Polarity.NEGATIVE),
                new SubSeed("sub_deadline_met", "cat_execution", "Соблюдение сроков", Polarity.POSITIVE),
                new SubSeed("sub_quality_high", "cat_execution", "Высокое качество", Polarity.POSITIVE),
                new SubSeed("sub_deadlines_fail", "cat_execution", "Срыв сроков", Polarity.NEGATIVE),
                new SubSeed("sub_quality_low", "cat_execution", "Низкое качество", Polarity.NEGATIVE),
                new SubSeed("sub_team_support", "cat_collaboration", "Поддержка команды", Polarity.POSITIVE),
                new SubSeed("sub_knowledge_share", "cat_collaboration", "Обмен знаниями", Polarity.POSITIVE),
                new SubSeed("sub_blame", "cat_collaboration", "Поиск виноватых", Polarity.NEGATIVE),
                new SubSeed("sub_conflict", "cat_collaboration", "Провокация конфликтов", Polarity.NEGATIVE)
        );

        for (SubSeed s : subs) {
            Subcategory subcategory = new Subcategory();
            subcategory.setId(s.id());
            subcategory.setCategory(categoryRepository.getReferenceById(s.categoryId()));
            subcategory.setName(s.name());
            subcategory.setPolarity(s.polarity());
            subcategory.setActive(true);
            subcategory.setCreatedAt(now);
            subcategory.setUpdatedAt(now);
            subcategoryRepository.save(subcategory);
        }
    }

    private void seedReviews() {
        if (reviewRepository.count() >= 50) {
            return;
        }

        List<Subcategory> subcategories = subcategoryRepository.findAll();
        List<Subcategory> positives = subcategories.stream().filter(s -> s.getPolarity() == Polarity.POSITIVE).toList();
        List<Subcategory> negatives = subcategories.stream().filter(s -> s.getPolarity() == Polarity.NEGATIVE).toList();
        Random random = new Random(42);

        List<String> persons = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            persons.add("p_" + i);
        }

        int created = 0;
        for (String author : persons) {
            for (String target : persons) {
                if (author.equals(target)) {
                    continue;
                }
                if (created >= 50) {
                    return;
                }
                ContextType contextType = pickContextType(created);
                String contextRef = pickContextRef(contextType, created);

                if (reviewRepository.findByAuthorPersonIdAndTargetPersonIdAndContextTypeAndContextRefAndDeletedFalse(
                        author, target, contextType, contextRef).isPresent()) {
                    continue;
                }

                boolean positive = random.nextBoolean();
                List<Subcategory> source = positive ? positives : negatives;
                int tagCount = 1 + random.nextInt(3);
                Set<Subcategory> tags = new HashSet<>();
                while (tags.size() < tagCount) {
                    tags.add(source.get(random.nextInt(source.size())));
                }

                Review review = new Review();
                review.setId("rev_" + UUID.randomUUID());
                review.setCreatedAt(OffsetDateTime.now().minusDays(random.nextInt(20)));
                review.setUpdatedAt(OffsetDateTime.now().minusDays(random.nextInt(10)));
                review.setAuthorPersonId(author);
                review.setTargetPersonId(target);
                review.setContextType(contextType);
                review.setContextRef(contextRef);
                review.setSentiment(positive ? Sentiment.POSITIVE : Sentiment.NEGATIVE);
                review.setRating(positive ? 4 + random.nextInt(2) : 1 + random.nextInt(2));
                review.setComment(positive ? "Сильная работа в контексте задачи" : "Нужны улучшения по процессу и коммуникации");
                review.setDeleted(false);
                review.setTags(tags);
                reviewRepository.save(review);
                created++;
            }
        }
    }

    private ContextType pickContextType(int index) {
        int mod = index % 3;
        if (mod == 0) {
            return ContextType.TASK;
        }
        if (mod == 1) {
            return ContextType.EPISODE;
        }
        return ContextType.HALF_YEAR_REVIEW;
    }

    private String pickContextRef(ContextType type, int index) {
        return switch (type) {
            case TASK -> "task_" + ((index % 10) + 1);
            case EPISODE -> "episode_" + ((index % 5) + 1);
            case HALF_YEAR_REVIEW -> "h1_2026";
        };
    }

    private record SubSeed(String id, String categoryId, String name, Polarity polarity) {
    }
}
