package com.example.services;

import ch.qos.logback.core.joran.sanity.Pair;
import com.example.dto.internal.BaseApiResponse;
import com.example.dto.internal.BlogDetails;
import com.example.dto.req.UpdateUserProfile;
import com.example.dto.res.*;
import com.example.entities.*;
import com.example.repository.*;
import com.example.utils.Mappers;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsersService {
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final BlogRepository blogRepository;
    private final BlogCategoryLinkRepository blogCategoryLinkRepository;
    private final CategoryRepository categoryRepository;
    private final CommentRepository commentRepository;

    public List<UserDetails> getAllUsers() {
        List<Users> users = userRepository.findAll();
        List<UserDetails> response = new ArrayList<>();

        users.forEach(user -> {
            UserDetails userDetails = Mappers.mapToUserDetails(user);
            response.add(userDetails);
        });

        return response;
    }

    public UserDetails getUserDetailsById(String userId) {
        Users user =  userRepository.findById(userId).orElseThrow(
                ()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found for this id"));

        return Mappers.mapToUserDetails(user);
    }

    public List<BlogCardDetails> getLikedBlogsOfUser(String userId) {
        // data fetching
        List<Likes> likes = likeRepository.findAllByUserId(userId);
        List<String> blogIds = getBlogIds(likes);
        if (blogIds.isEmpty()) return Collections.emptyList();

        List<Blog> blogs = blogRepository.findAllById(blogIds);
        List<BlogCardDetails> response = new ArrayList<>();
        List<BlogCategoryLink> blogCategoryLinks = blogCategoryLinkRepository.findAllByBlogId(blogIds);
        List<String> categoryIdCollection = getCategoryIds(blogCategoryLinks);
        List<Category> categories = categoryRepository.findCategoriesByIds(categoryIdCollection.stream().toList());
        Map<String, Category> categoryMap = categories
                .stream()
                .collect(Collectors.toMap(Category::getId, category -> category));
        Map<String, List<CategoryEntry>> blogCategoryMap = getBlogCategoryMap(blogCategoryLinks, categoryMap);

        // data aggregation
        for (Blog b : blogs) {
            BlogCardDetails blogCardDetails = BlogCardDetails.builder()
                    .blogId(b.getId())
                    .description(b.getDescription())
                    .categories(blogCategoryMap.getOrDefault(b.getId(), Collections.emptyList()))
                    .createdOn(b.getCreatedAt())
                    .heading(b.getHeading())
                    .imageUrl(b.getImageUrl())
                    .build();
            response.add(blogCardDetails);
        }

        // data response
        return response;
    }

    private Map<String, List<CategoryEntry>> getBlogCategoryMap(List<BlogCategoryLink> blogCategoryLinks, Map<String, Category> categoryMap) {
        return blogCategoryLinks.stream()
                         .collect(Collectors.toMap(
                                 BlogCategoryLink::getBlogId,
                                 blogCategoryLink -> getCategoryEntry(blogCategoryLink, categoryMap),
                                 (existingList, newList) -> {
                                     existingList.addAll(newList);
                                     return existingList;
                                 }
                         ));
    }


    private List<CategoryEntry> getCategoryEntry(BlogCategoryLink blogCategoryLink, Map<String, Category> categoryMap) {
        Category category = categoryMap.get(blogCategoryLink.getCategoryId());
        if(category == null) {
            return Collections.emptyList();
        }

        return List.of(new CategoryEntry(category.getId(), category.getName()));
    }

    private List<String> getBlogIds(List<Likes> likes) {
        return likes.stream()
                    .map(Likes::getBlogId)
                    .collect(Collectors.toList());
    }

    private List<String> getCategoryIds(List<BlogCategoryLink> blogCategoryLinks) {
        List<String> categoryIdCollection = new ArrayList<>(List.of());
        blogCategoryLinks.forEach(blogCategoryLink -> {
            categoryIdCollection.add(blogCategoryLink.getCategoryId());
        });

        return categoryIdCollection;
    }

    public List<CommentDetails> getCommentsOfUser(String userId) {
        if (userId == null || userId.isEmpty()) {
            return Collections.emptyList();
        }
        Users user = userRepository.findById(userId).orElse(null);
        if(user == null) {
            return Collections.emptyList();
        }

        List<Comment> comments = commentRepository.findAllByUserId(userId);
        String username = user.getName();

        if (comments.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> blogIds = comments.stream()
                .map(Comment::getBlogId)
                .filter(Objects::nonNull) // Prevents possible null blogIds
                .distinct()
                .collect(Collectors.toList());

        Map<String, BlogDetails> blogIdDetailsMap = Collections.emptyMap() ;
        if(!blogIds.isEmpty()) {
            blogIdDetailsMap = blogRepository.findAllById(blogIds)
                          .stream()
                          .collect(Collectors.toMap(
                                  Blog::getId,
                                  b -> new BlogDetails(b.getHeading(), b.getContent())
                          ));
        }

        List<CommentDetails> result = new ArrayList<>();
        for (Comment c : comments) {
            BlogDetails blogDetails = blogIdDetailsMap.get(c.getBlogId());

            // Handle cases where the blog is missing
            String blogName = (blogDetails != null) ? blogDetails.getName() : "Unknown Blog";
            CommentDetails commentDetail = new CommentDetails(
                    c.getId(),
                    c.getBlogId(),
                    blogName,
                    userId,
                    username,
                    c.getBody(),
                    c.getCreatedAt());
            result.add(commentDetail);
        }

        return result;
    }

    public BaseApiResponse updateUserProfileDetails(String userId, UpdateUserProfile updateUserProfile) {
        Users users = userRepository.findById(userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exist")
        );

        if (updateUserProfile.getAbout() != null) {
            users.setAbout(updateUserProfile.getAbout());
        }
        if (updateUserProfile.getFacebook() != null) {
            users.setFacebook(updateUserProfile.getFacebook());
        }
        if (updateUserProfile.getInstagram() != null) {
            users.setInstagram(updateUserProfile.getInstagram());
        }
        if (updateUserProfile.getName() != null) {
            users.setName(updateUserProfile.getName());
        }
        if (updateUserProfile.getLinkedin() != null) {
            users.setLinkedin(updateUserProfile.getLinkedin());
        }

        // Save the updated user details in the database
        userRepository.save(users);

        return new BaseApiResponse("User profile updated successfully");
    }

    public UserProfileDetails getUserDetails(String id) {
        Users user = userRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
        );

        // Creating a SocialMediaLinks object to encapsulate social media details
        UserProfileDetails.SocialMediaLinks socialMediaLinks = new UserProfileDetails.SocialMediaLinks(
                user.getLinkedin(),
                user.getInstagram(),
                user.getFacebook()
        );

        // Constructing the UserProfileDetails object
        return new UserProfileDetails(
                user.getName(),
                user.getGender(),
                user.getAbout(),
                user.getEmail(),
                user.getCreatedAt(),
                socialMediaLinks
        );
    }
}
