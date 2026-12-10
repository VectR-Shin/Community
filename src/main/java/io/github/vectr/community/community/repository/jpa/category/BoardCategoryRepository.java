package io.github.vectr.community.community.repository.jpa.category;

import io.github.vectr.community.community.entity.board.BoardCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BoardCategoryRepository extends JpaRepository<BoardCategory, Long> {

}
