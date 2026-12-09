package com.IMADWRGH.task_manager.entities;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "board")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Board {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    // One Board has many role-bearing memberships (owners / editors / viewers)
    @OneToMany(mappedBy = "board", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BoardMembership> memberships = new ArrayList<>();

    // One Board has many Swimlanes
    @OneToMany(mappedBy = "board", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<Swimlane> swimlanes = new ArrayList<>();

    // One Board has many Labels
    @OneToMany(mappedBy = "board", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Label> labels = new ArrayList<>();

    public void addSwimlane(Swimlane swimlane) {
        swimlanes.add(swimlane);
        swimlane.setBoard(this);
    }

    public void addMembership(BoardMembership membership) {
        memberships.add(membership);
        membership.setBoard(this);
    }
}
