package mk.ukim.finki.wp.eimt_lab.service.domain;

import java.util.List;
import mk.ukim.finki.wp.eimt_lab.model.view.BookDetailsView;

public interface BookDetailsViewService {
    List<BookDetailsView> findAll();

    List<BookDetailsView> findByAuthorName(String authorName);
}
