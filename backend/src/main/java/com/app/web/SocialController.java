package com.app.web;

import com.app.domain.Brand;
import com.app.domain.AlcoholType;
import com.app.domain.BrandComment;
import com.app.domain.Favorite;
import com.app.domain.NotificationSubscription;
import com.app.domain.Photo;
import com.app.domain.Product;
import com.app.domain.ProductComment;
import com.app.domain.Rating;
import com.app.domain.TargetType;
import com.app.domain.UserEntity;
import com.app.repository.BrandCommentRepository;
import com.app.repository.BrandRepository;
import com.app.repository.FavoriteRepository;
import com.app.repository.NotificationSubscriptionRepository;
import com.app.repository.PhotoRepository;
import com.app.repository.ProductCommentRepository;
import com.app.repository.ProductRepository;
import com.app.repository.RatingRepository;
import com.app.service.CurrentUserService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SocialController {
    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;
    private final ProductCommentRepository productCommentRepository;
    private final BrandCommentRepository brandCommentRepository;
    private final RatingRepository ratingRepository;
    private final FavoriteRepository favoriteRepository;
    private final NotificationSubscriptionRepository subscriptionRepository;
    private final PhotoRepository photoRepository;
    private final CurrentUserService currentUserService;
    private final SimpMessagingTemplate messagingTemplate;

    public SocialController(
            BrandRepository brandRepository,
            ProductRepository productRepository,
            ProductCommentRepository productCommentRepository,
            BrandCommentRepository brandCommentRepository,
            RatingRepository ratingRepository,
            FavoriteRepository favoriteRepository,
            NotificationSubscriptionRepository subscriptionRepository,
            PhotoRepository photoRepository,
            CurrentUserService currentUserService,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.brandRepository = brandRepository;
        this.productRepository = productRepository;
        this.productCommentRepository = productCommentRepository;
        this.brandCommentRepository = brandCommentRepository;
        this.ratingRepository = ratingRepository;
        this.favoriteRepository = favoriteRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.photoRepository = photoRepository;
        this.currentUserService = currentUserService;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping("/brands")
    public Brand createBrand(@RequestHeader(value = "X-User-Email", required = false) String email, @RequestBody BrandRequest request) {
        UserEntity user = currentUserService.resolve(email);
        Brand brand = new Brand();
        brand.setName(request.name());
        brand.setDescription(request.description());
        brand.setCreatedBy(user);
        return brandRepository.save(brand);
    }

    @GetMapping("/brands")
    public List<Brand> listBrands() {
        return brandRepository.findAll();
    }

    @PostMapping("/brands/{brandId}/products")
    public Product createProduct(@PathVariable Long brandId, @RequestBody ProductRequest request) {
        Product product = new Product();
        product.setBrand(brandRepository.findById(brandId).orElseThrow());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setAlcoholType(request.alcoholType());
        product.setComposition(request.composition());
        product.setAlcoholByVolume(request.alcoholByVolume());
        product.setBitternessIbu(request.bitternessIbu());
        product.setSugarGPerL(request.sugarGPerL());
        product.setAgingMonths(request.agingMonths());
        product.setServingTemperature(request.servingTemperature());
        product.setCountryOfOrigin(request.countryOfOrigin());
        return productRepository.save(product);
    }

    @GetMapping("/brands/{brandId}/products")
    public List<Product> listProducts(@PathVariable Long brandId) {
        return productRepository.findByBrandId(brandId);
    }

    @GetMapping("/products/{productId}")
    public Product getProduct(@PathVariable Long productId) {
        return productRepository.findById(productId).orElseThrow();
    }

    @PostMapping("/products/{productId}/comments")
    public ProductComment addProductComment(
            @PathVariable Long productId,
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestBody ProductCommentRequest request
    ) {
        UserEntity user = currentUserService.resolve(email);
        ProductComment comment = new ProductComment();
        comment.setProduct(productRepository.findById(productId).orElseThrow());
        comment.setAuthor(user);
        comment.setText(request.text());
        if (request.parentCommentId() != null) {
            comment.setParentComment(productCommentRepository.findById(request.parentCommentId()).orElseThrow());
        }
        ProductComment saved = productCommentRepository.save(comment);
        messagingTemplate.convertAndSend("/topic/products/" + productId + "/comments", saved);
        return saved;
    }

    @GetMapping("/products/{productId}/comments")
    public List<ProductComment> listProductComments(@PathVariable Long productId) {
        return productCommentRepository.findByProductId(productId);
    }

    @PostMapping("/brands/{brandId}/comments")
    public BrandComment addBrandComment(
            @PathVariable Long brandId,
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestBody CommentRequest request
    ) {
        UserEntity user = currentUserService.resolve(email);
        BrandComment comment = new BrandComment();
        comment.setBrand(brandRepository.findById(brandId).orElseThrow());
        comment.setAuthor(user);
        comment.setText(request.text());
        BrandComment saved = brandCommentRepository.save(comment);
        messagingTemplate.convertAndSend("/topic/brands/" + brandId + "/comments", saved);
        return saved;
    }

    @GetMapping("/brands/{brandId}/comments")
    public List<BrandComment> listBrandComments(@PathVariable Long brandId) {
        return brandCommentRepository.findByBrandId(brandId);
    }

    @PostMapping("/ratings")
    public Rating rate(
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestBody RateRequest request
    ) {
        UserEntity user = currentUserService.resolve(email);
        Rating rating = ratingRepository
                .findByUserIdAndTargetTypeAndTargetId(user.getId(), request.targetType(), request.targetId())
                .orElseGet(Rating::new);
        rating.setUser(user);
        rating.setTargetType(request.targetType());
        rating.setTargetId(request.targetId());
        rating.setValue(request.value());
        return ratingRepository.save(rating);
    }

    @PostMapping("/favorites")
    public Favorite addFavorite(
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestBody TargetRequest request
    ) {
        UserEntity user = currentUserService.resolve(email);
        Favorite favorite = favoriteRepository
                .findByUserIdAndTargetTypeAndTargetId(user.getId(), request.targetType(), request.targetId())
                .orElseGet(Favorite::new);
        favorite.setUser(user);
        favorite.setTargetType(request.targetType());
        favorite.setTargetId(request.targetId());
        return favoriteRepository.save(favorite);
    }

    @DeleteMapping("/favorites")
    public void removeFavorite(
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestBody TargetRequest request
    ) {
        UserEntity user = currentUserService.resolve(email);
        favoriteRepository.findByUserIdAndTargetTypeAndTargetId(user.getId(), request.targetType(), request.targetId())
                .ifPresent(favoriteRepository::delete);
    }

    @GetMapping("/favorites")
    public List<Favorite> favorites(@RequestHeader(value = "X-User-Email", required = false) String email) {
        return favoriteRepository.findByUserId(currentUserService.resolve(email).getId());
    }

    @PostMapping("/subscriptions")
    public NotificationSubscription subscribe(
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestBody TargetRequest request
    ) {
        UserEntity user = currentUserService.resolve(email);
        NotificationSubscription subscription = subscriptionRepository
                .findByUserIdAndTargetTypeAndTargetId(user.getId(), request.targetType(), request.targetId())
                .orElseGet(NotificationSubscription::new);
        subscription.setUser(user);
        subscription.setTargetType(request.targetType());
        subscription.setTargetId(request.targetId());
        return subscriptionRepository.save(subscription);
    }

    @GetMapping("/subscriptions")
    public List<NotificationSubscription> subscriptions(@RequestHeader(value = "X-User-Email", required = false) String email) {
        return subscriptionRepository.findByUserId(currentUserService.resolve(email).getId());
    }

    @PostMapping("/photos")
    public Photo addPhoto(
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestBody PhotoRequest request
    ) {
        UserEntity user = currentUserService.resolve(email);
        Photo photo = new Photo();
        photo.setTargetType(request.targetType());
        photo.setTargetId(request.targetId());
        photo.setUrl(request.url());
        photo.setCreatedBy(user);
        return photoRepository.save(photo);
    }

    @GetMapping("/photos/{targetType}/{targetId}")
    public List<Photo> photos(@PathVariable TargetType targetType, @PathVariable Long targetId) {
        return photoRepository.findByTargetTypeAndTargetId(targetType, targetId);
    }

    @GetMapping("/share/{targetType}/{targetId}")
    public String share(@PathVariable TargetType targetType, @PathVariable Long targetId) {
        return "/public/" + targetType.name().toLowerCase() + "/" + targetId;
    }

    public record BrandRequest(@NotBlank String name, String description) {
    }
    public record ProductRequest(
            @NotBlank String name,
            String description,
            AlcoholType alcoholType,
            String composition,
            Double alcoholByVolume,
            Integer bitternessIbu,
            Double sugarGPerL,
            Integer agingMonths,
            String servingTemperature,
            String countryOfOrigin
    ) {
    }
    public record CommentRequest(@NotBlank String text) {
    }
    public record ProductCommentRequest(@NotBlank String text, Long parentCommentId) {
    }
    public record RateRequest(TargetType targetType, Long targetId, @Min(1) @Max(5) int value) {
    }
    public record TargetRequest(TargetType targetType, Long targetId) {
    }
    public record PhotoRequest(TargetType targetType, Long targetId, @NotBlank String url) {
    }
}
