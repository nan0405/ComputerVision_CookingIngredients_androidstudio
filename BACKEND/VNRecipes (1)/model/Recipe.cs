using System;
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace VietRecipes.API.Models
{
    [Table("recipes")]
    public class Recipe
    {
        public int Id { get; set; }

        public string Title { get; set; }

        public string Slug { get; set; }

        public string Category { get; set; }

        public string Cuisine { get; set; }

        public string Difficulty { get; set; }

        [Column("prep_minutes")]
        public int PrepMinutes { get; set; }

        [Column("cook_minutes")]
        public int CookMinutes { get; set; }

        public int Servings { get; set; }

        public string Ingredients { get; set; }

        public string Steps { get; set; }

        public string Notes { get; set; }

        [Column("image_url")]
        public string ImageUrl { get; set; }

        [Column("created_at")]
        public DateTime CreatedAt { get; set; }
    }
}